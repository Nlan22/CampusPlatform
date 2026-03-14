package com.campus.sh.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO, value = "id")
    private Long id;
    @TableField(value = "password_hash")
    private String password;
    @TableField(value = "email")
    private String email;
    @TableField(value = "phone")
    private String phone;
    @TableField(value = "nickname")
    private String nickname;
    @TableField(value = "avatar_url")
    private String avatar;
    @TableField(value = "role")
    private String role;
    @TableField(value = "status")
    private Integer status;
    @TableField(value = "created_at")
    private LocalDateTime createdAt;
    @TableField(value = "updated_at")
    private LocalDateTime updatedAt;
    @TableField(value = "avatar_audit_status")
    private String avatarAuditStatus;
    @TableField(value = "student_id")
    private String studentId;
    @TableField(value = "qq")
    private String qq;
    @TableField(exist = false)
    private Integer studentIdVerified; // 学生身份认证状态：0-未认证，1-已认证，2-认证失败
    @TableField(exist = false)
    private String verificationDocUrl; // 认证材料URL
}
