package com.campus.sh.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("chat_session")
public class ChatSession {
    @TableId(type = IdType.AUTO)
    private Long id;

    // 对应数据库中的 user_a / user_b
    @TableField("user_a")
    private Long userA;

    @TableField("user_b")
    private Long userB;

    // 对应数据库中的 unread_a / unread_b
    @TableField("unread_a")
    private Integer unreadA;

    @TableField("unread_b")
    private Integer unreadB;

    // 对应数据库中的 last_msg / last_msg_at
    @TableField("last_msg")
    private String lastMsg;

    @TableField("last_msg_at")
    private LocalDateTime lastMsgAt;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 非数据库字段，用于前端显示对方用户信息
    @TableField(exist = false)
    private User peer;
}
