package com.campus.sh.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.sh.dto.ChatSendRequest;
import com.campus.sh.entity.ChatMessage;
import com.campus.sh.entity.ChatSession;
import com.campus.sh.entity.User;
import com.campus.sh.mapper.ChatMessageMapper;
import com.campus.sh.mapper.ChatSessionMapper;
import com.campus.sh.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;

@Service
public class ChatService {

    private static final Logger logger = LoggerFactory.getLogger(ChatService.class);
    
    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;
    private final UserMapper userMapper;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatService(ChatSessionMapper chatSessionMapper, ChatMessageMapper chatMessageMapper, UserMapper userMapper, SimpMessagingTemplate messagingTemplate) {
        this.chatSessionMapper = chatSessionMapper;
        this.chatMessageMapper = chatMessageMapper;
        this.userMapper = userMapper;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    public ChatSession createOrGetSession(Long userId, Long peerId) {
        logger.info("用户 [{}] 与用户 [{}] 创建或获取聊天会话", userId, peerId);
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<ChatSession>()
                .and(q -> q.eq(ChatSession::getUserA, userId).eq(ChatSession::getUserB, peerId)
                        .or().eq(ChatSession::getUserA, peerId).eq(ChatSession::getUserB, userId));
        ChatSession session = chatSessionMapper.selectOne(wrapper);
        if (session != null) {
            logger.debug("聊天会话已存在，ID: {}", session.getId());
            return session;
        }
        ChatSession cs = new ChatSession();
        cs.setUserA(userId);
        cs.setUserB(peerId);
        cs.setUnreadA(0);
        cs.setUnreadB(0);
        cs.setCreatedAt(LocalDateTime.now());
        cs.setUpdatedAt(LocalDateTime.now());
        chatSessionMapper.insert(cs);
        logger.info("聊天会话创建成功，ID: {}", cs.getId());
        return cs;
    }

    @Transactional
    public ChatMessage sendMessage(Long senderId, ChatSendRequest req) {
        logger.info("用户 [{}] 发送消息，会话ID: {}", senderId, req.getSessionId());
        ChatSession session = chatSessionMapper.selectById(req.getSessionId());
        if (session == null) {
            logger.warn("会话不存在，ID: {}", req.getSessionId());
            throw new IllegalArgumentException("会话不存在");
        }
        if (!Objects.equals(session.getUserA(), senderId) && !Objects.equals(session.getUserB(), senderId)) {
            logger.warn("用户 [{}] 无权发送消息到会话 [{}]", senderId, req.getSessionId());
            throw new IllegalArgumentException("无权发送");
        }
        ChatMessage msg = new ChatMessage();
        msg.setSessionId(req.getSessionId());
        msg.setSenderId(senderId);
        msg.setContentType(req.getContentType());
        msg.setContent(req.getContent());
        msg.setItemIdRef(req.getItemIdRef());
        msg.setCreatedAt(LocalDateTime.now());
        chatMessageMapper.insert(msg);

        // 更新会话的最新消息与时间及未读计数（未读字段为内存字段，不一定持久化到数据库）
        session.setLastMsg(req.getContent());
        session.setLastMsgAt(LocalDateTime.now());
        if (Objects.equals(session.getUserA(), senderId)) {
            session.setUnreadB((session.getUnreadB() == null ? 0 : session.getUnreadB()) + 1);
        } else {
            session.setUnreadA((session.getUnreadA() == null ? 0 : session.getUnreadA()) + 1);
        }
        chatSessionMapper.updateById(session);
        logger.debug("消息发送成功，ID: {}", msg.getId());

        // 推送给对端
        Long target = Objects.equals(session.getUserA(), senderId) ? session.getUserB() : session.getUserA();
        messagingTemplate.convertAndSendToUser(String.valueOf(target), "/queue/messages", msg);
        logger.debug("消息已推送给用户 [{}]", target);
        return msg;
    }

    public Page<ChatSession> listSessions(Long userId, int page, int size) {
        logger.info("用户 [{}] 查询聊天会话列表，页码: {}, 每页条数: {}", userId, page, size);
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<ChatSession>()
                .and(q -> q.eq(ChatSession::getUserA, userId).or().eq(ChatSession::getUserB, userId))
                .orderByDesc(ChatSession::getLastMsgAt);
        Page<ChatSession> result = chatSessionMapper.selectPage(Page.of(page, size), wrapper);
        
        // 为每个会话填充对方用户信息
        for (ChatSession session : result.getRecords()) {
            Long peerId = Objects.equals(session.getUserA(), userId) ? session.getUserB() : session.getUserA();
            User peer = userMapper.selectById(peerId);
            session.setPeer(peer);
        }
        
        logger.debug("聊天会话列表查询成功，总条数: {}, 总页数: {}", result.getTotal(), result.getPages());
        return result;
    }

    public Page<ChatMessage> listMessages(Long sessionId, int page, int size) {
        logger.info("查询会话消息列表，会话ID: {}, 页码: {}, 每页条数: {}", sessionId, page, size);
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getSessionId, sessionId)
                .orderByDesc(ChatMessage::getCreatedAt);
        Page<ChatMessage> result = chatMessageMapper.selectPage(Page.of(page, size), wrapper);
        logger.debug("会话消息列表查询成功，总条数: {}, 总页数: {}", result.getTotal(), result.getPages());
        return result;
    }

    @Transactional
    public void markSessionAsRead(Long sessionId, Long userId) {
        logger.info("用户 [{}] 标记会话 [{}] 为已读", userId, sessionId);
        ChatSession session = chatSessionMapper.selectById(sessionId);
        if (session == null) {
            logger.warn("会话不存在，ID: {}", sessionId);
            throw new IllegalArgumentException("会话不存在");
        }
        if (!Objects.equals(session.getUserA(), userId) && !Objects.equals(session.getUserB(), userId)) {
            logger.warn("用户 [{}] 无权操作会话 [{}]", userId, sessionId);
            throw new IllegalArgumentException("无权操作");
        }
        // 重置未读计数
        if (Objects.equals(session.getUserA(), userId)) {
            session.setUnreadA(0);
        } else {
            session.setUnreadB(0);
        }
        chatSessionMapper.updateById(session);
        logger.debug("会话已标记为已读，ID: {}", sessionId);
    }

    @Transactional
    public void deleteSession(Long sessionId, Long userId) {
        logger.info("用户 [{}] 删除会话 [{}]", userId, sessionId);
        ChatSession session = chatSessionMapper.selectById(sessionId);
        if (session == null) {
            logger.warn("会话不存在，ID: {}", sessionId);
            throw new IllegalArgumentException("会话不存在");
        }
        if (!Objects.equals(session.getUserA(), userId) && !Objects.equals(session.getUserB(), userId)) {
            logger.warn("用户 [{}] 无权删除会话 [{}]", userId, sessionId);
            throw new IllegalArgumentException("无权操作");
        }
        // 删除会话相关的所有消息
        LambdaQueryWrapper<ChatMessage> messageWrapper = new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getSessionId, sessionId);
        chatMessageMapper.delete(messageWrapper);
        // 删除会话
        chatSessionMapper.deleteById(sessionId);
        logger.debug("会话已删除，ID: {}", sessionId);
    }
}
