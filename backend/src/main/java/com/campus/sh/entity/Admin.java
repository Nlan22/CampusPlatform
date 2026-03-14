package com.campus.sh.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("admin")
public class Admin {
    @TableId(type = IdType.AUTO, value = "id")
    private Long id;
    private String username;
    @TableField("password_hash")
    private String passwordHash;
    private String nickname;
    // createdAt和updatedAt由数据库自动生成，不需要手动设置
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
