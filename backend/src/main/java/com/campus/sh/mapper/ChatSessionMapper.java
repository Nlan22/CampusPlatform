package com.campus.sh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.sh.entity.ChatSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ChatSessionMapper extends BaseMapper<ChatSession> {
    List<ChatSession> selectByUserId(@Param("userId") Long userId);
}
