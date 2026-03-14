package com.campus.sh.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.sh.common.Result;
import com.campus.sh.dto.ChatSendRequest;
import com.campus.sh.entity.ChatMessage;
import com.campus.sh.entity.ChatSession;
import com.campus.sh.service.ChatService;
import com.campus.sh.util.SecurityUtils;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

/**
 * 聊天控制器，处理聊天会话的创建、查询和消息的发送、查询等请求
 */
@RestController
@RequestMapping("/chat")
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    private final ChatService chatService;

    /**
     * 构造函数，注入聊天服务
     * @param chatService 聊天服务
     */
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * 创建或获取聊天会话接口
     * @param peerId 对方用户ID
     * @return 创建或获取成功返回会话信息，失败返回错误信息
     */
    @PostMapping("/sessions")
    @com.campus.sh.annotation.Log(operation = "创建聊天会话", target = "聊天")
    public Result createSession(@RequestParam Long peerId) {
        Long uid = SecurityUtils.currentUserId();
        log.info("创建或获取聊天会话请求：userId={}, peerId={}", uid, peerId);
        ChatSession session = chatService.createOrGetSession(uid, peerId);
        log.info("创建或获取聊天会话成功：sessionId={}, peerId={}", session.getId(), peerId);
        return Result.success(session);
    }

    /**
     * 查询当前用户的聊天会话列表接口
     * @param page 当前页码，默认为1
     * @param size 每页条数，默认为10
     * @return 会话列表，按最后一条消息时间倒序排列
     */
    @GetMapping("/sessions")
    public Result listSessions(@RequestParam(defaultValue = "1") int page,
                                                       @RequestParam(defaultValue = "10") int size) {
        Long uid = SecurityUtils.currentUserId();
        log.info("查询聊天会话列表请求：userId={}, page={}, size={}", uid, page, size);
        Page<ChatSession> sessions = chatService.listSessions(uid, page, size);
        log.info("查询聊天会话列表成功：userId={}, total={}", uid, sessions.getTotal());
        return Result.success(sessions);
    }

    /**
     * 查询特定会话的消息列表接口
     * @param id 会话ID
     * @param page 当前页码，默认为1
     * @param size 每页条数，默认为20
     * @return 消息列表，按发送时间倒序排列
     */
    @GetMapping("/sessions/{id}/messages")
    public Result listMessages(@PathVariable Long id,
                                                       @RequestParam(defaultValue = "1") int page,
                                                       @RequestParam(defaultValue = "20") int size) {
        log.info("查询会话消息列表请求：sessionId={}, page={}, size={}", id, page, size);
        Page<ChatMessage> messages = chatService.listMessages(id, page, size);
        log.info("查询会话消息列表成功：sessionId={}, total={}", id, messages.getTotal());
        return Result.success(messages);
    }

    /**
     * 发送消息接口
     * @param req 消息发送请求，包含会话ID、消息类型和内容
     * @return 发送成功返回消息信息，失败返回错误信息
     */
    @PostMapping("/messages")
    @com.campus.sh.annotation.Log(operation = "发送消息", target = "聊天")
    public Result send(@Valid @RequestBody ChatSendRequest req) {
        Long uid = SecurityUtils.currentUserId();
        log.info("发送消息请求：userId={}, sessionId={}, contentType={}", uid, req.getSessionId(), req.getContentType());
        ChatMessage message = chatService.sendMessage(uid, req);
        log.info("发送消息成功：messageId={}, sessionId={}, contentType={}", message.getId(), message.getSessionId(), message.getContentType());
        return Result.success(message);
    }

    /**
     * 标记会话为已读接口
     * @param id 会话ID
     * @return 标记成功返回成功信息，失败返回错误信息
     */
    @PutMapping("/sessions/{id}/read")
    @com.campus.sh.annotation.Log(operation = "标记会话已读", target = "聊天")
    public Result markAsRead(@PathVariable Long id) {
        Long uid = SecurityUtils.currentUserId();
        log.info("标记会话已读请求：userId={}, sessionId={}", uid, id);
        chatService.markSessionAsRead(id, uid);
        log.info("标记会话已读成功：userId={}, sessionId={}", uid, id);
        return Result.success("已标记为已读");
    }

    /**
     * 删除会话接口
     * @param id 会话ID
     * @return 删除成功返回成功信息，失败返回错误信息
     */
    @DeleteMapping("/sessions/{id}")
    @com.campus.sh.annotation.Log(operation = "删除会话", target = "聊天")
    public Result deleteSession(@PathVariable Long id) {
        Long uid = SecurityUtils.currentUserId();
        log.info("删除会话请求：userId={}, sessionId={}", uid, id);
        chatService.deleteSession(id, uid);
        log.info("删除会话成功：userId={}, sessionId={}", uid, id);
        return Result.success("会话已删除");
    }
}
