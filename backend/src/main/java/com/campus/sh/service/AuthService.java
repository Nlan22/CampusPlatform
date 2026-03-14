package com.campus.sh.service;


import com.campus.sh.dto.LoginRequest;
import com.campus.sh.dto.RegisterRequest;
import com.campus.sh.entity.User;

import com.campus.sh.mapper.UserMapper;
import com.campus.sh.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


import java.util.UUID;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public String register(RegisterRequest req) {
        logger.info("用户注册请求，手机号: {}", req.getPhone());
        
        // 验证手机号格式
        String phoneRegex = "^1[013-9]\\d{9}$";
        if (!req.getPhone().matches(phoneRegex)) {
            logger.warn("手机号格式不正确: {}", req.getPhone());
            throw new IllegalArgumentException("手机号格式不正确，必须以1开头，第二位数不能为2，总数11位");
        }
        
        // 检查手机号是否已注册
        User phoneExists = userMapper.selectByPhone(req.getPhone());
        if (phoneExists != null) {
            logger.warn("手机号已注册: {}", req.getPhone());
            throw new IllegalArgumentException("手机号已注册");
        }
        
        // 检查邮箱是否已注册（如果提供了邮箱）
        if (req.getEmail() != null && !req.getEmail().isEmpty()) {
            User emailExists = userMapper.selectByEmail(req.getEmail());
            if (emailExists != null) {
                logger.warn("邮箱已注册: {}", req.getEmail());
                throw new IllegalArgumentException("邮箱已注册");
            }
        }
        
        User u = new User();
        u.setEmail(req.getEmail());
        u.setPhone(req.getPhone());
        u.setPassword(passwordEncoder.encode(req.getPassword())); // 加密存储密码
        
        // 如果没有提供nickname，自动生成一个
        if (req.getNickname() == null || req.getNickname().isEmpty()) {
            // 生成默认昵称
            String uuid = UUID.randomUUID().toString().replace("-", "");
            u.setNickname("用户" + uuid.substring(0, 8));
        } else {
            u.setNickname(req.getNickname());
        }
        

        u.setRole("USER"); // 普通用户
        u.setStatus(1); // 设置默认状态为1（激活）
        u.setAvatarAuditStatus("APPROVED"); // 设置默认头像审核状态为已通过
        // created_at和updated_at由数据库自动生成，不需要手动设置
        u.setCreatedAt(null);
        u.setUpdatedAt(null);
        userMapper.insert(u);
        logger.info("用户注册成功，ID: {}, 昵称: {}", u.getId(), u.getNickname());
        return jwtUtil.generateToken(u.getPhone()); // 使用手机号生成token
    }

    public String login(LoginRequest req) {
        logger.info("用户登录请求，手机号: {}, 密码: {}", req.getPhone(), req.getPassword());
        try {
            // 直接验证密码，不使用 authenticationManager
            User user = userMapper.selectByPhone(req.getPhone());
            logger.info("用户查询结果: {}", user != null ? "成功" : "失败");
            
            if (user != null) {
                logger.info("用户查询成功，手机号: {}, 数据库密码: {}", req.getPhone(), user.getPassword());
                
                // 检查密码是否为明文（长度较短且不包含特殊字符）
                boolean passwordMatch = false;
                
                if (user.getPassword() != null) {
                    logger.info("密码长度: {}", user.getPassword().length());
                    
                    if (user.getPassword().length() < 20) {
                        // 可能是明文密码，直接比较
                        logger.info("使用明文密码验证");
                        passwordMatch = req.getPassword().equals(user.getPassword());
                        logger.info("明文密码验证结果: {}", passwordMatch);
                    } else {
                        // 使用密码加密器验证
                        logger.info("使用加密密码验证");
                        passwordMatch = passwordEncoder.matches(req.getPassword(), user.getPassword());
                        logger.info("加密密码验证结果: {}", passwordMatch);
                    }
                } else {
                    logger.warn("数据库密码为null");
                    passwordMatch = false;
                }
                
                if (passwordMatch) {
                    // 设置用户token有效期为2小时
                    logger.info("准备生成token");
                    try {
                        String token = jwtUtil.generateToken(req.getPhone()); // 使用手机号生成token
                        logger.info("token生成成功，长度: {}", token.length());
                        logger.info("用户登录成功，手机号: {}", req.getPhone());
                        return token;
                    } catch (Exception e) {
                        logger.error("token生成失败: {}, 异常类型: {}", e.getMessage() != null ? e.getMessage() : "未知错误", e.getClass().getName());
                        e.printStackTrace();
                        throw new IllegalArgumentException("登录失败: token生成失败");
                    }
                } else {
                    logger.warn("密码验证失败，手机号: {}, 输入密码: {}, 数据库密码: {}", req.getPhone(), req.getPassword(), user.getPassword());
                    throw new IllegalArgumentException("登录失败: 密码错误");
                }
            } else {
                logger.warn("用户不存在，手机号: {}", req.getPhone());
                throw new IllegalArgumentException("登录失败: 用户不存在");
            }
        } catch (Exception e) {
            logger.warn("用户登录失败，手机号: {}, 原因: {}, 异常类型: {}", req.getPhone(), e.getMessage() != null ? e.getMessage() : "未知错误", e.getClass().getName());
            e.printStackTrace();
            throw new IllegalArgumentException("登录失败");
        }
    }
    
    /**
     * 刷新令牌，实现自动续期功能
     * @param token 原令牌
     * @return 新令牌
     */
    public String refreshToken(String token) {
        logger.info("刷新令牌请求");
        try {
            return jwtUtil.refreshToken(token);
        } catch (Exception e) {
            logger.warn("令牌刷新失败: {}", e.getMessage());
            throw new IllegalArgumentException("令牌无效");
        }
    }
}
