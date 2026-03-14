package com.campus.sh.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RegisterRequest {
    private String email;
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[013-9]\\d{9}$", message = "手机号格式不正确，必须以1开头，第二位数不能为2，总数11位")
    private String phone;
    @NotBlank(message = "密码不能为空")
    private String password;
    private String nickname; // 昵称不再是必填字段
}
