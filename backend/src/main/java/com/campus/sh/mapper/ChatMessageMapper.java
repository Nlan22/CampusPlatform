package com.campus.sh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.sh.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
    /**
     * 根据会话ID查询消息列表
     * @param sessionId 会话ID
     * @return 消息列表
     */
    List<ChatMessage> selectBySessionId(@Param("sessionId") Long sessionId);
    
    /**
     * 根据会话ID查询消息列表，按时间倒序
     * @param sessionId 会话ID
     * @param limit 查询条数
     * @return 消息列表
     */
    List<ChatMessage> selectBySessionById(@Param("sessionId") Long sessionId, @Param("limit") Integer limit);
    
    /**
     * 获取特定会话的最新一条消息
     * @param sessionId 会话ID
     * @return 最新消息
     */
    ChatMessage selectLatestBySessionId(@Param("sessionId") Long sessionId);
}