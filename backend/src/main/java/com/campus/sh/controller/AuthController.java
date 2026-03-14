package com.campus.sh.controller;

import com.campus.sh.annotation.Log;
import com.campus.sh.common.Result;
import com.campus.sh.dto.LoginRequest;
import com.campus.sh.dto.RegisterRequest;
import com.campus.sh.entity.User;
import com.campus.sh.mapper.UserMapper;
import com.campus.sh.service.AuthService;
import com.campus.sh.util.SecurityUtils;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器，处理用户注册、登录和获取当前用户信息的请求
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    
    private final AuthService authService;
    private final UserMapper userMapper;


    /**
     * 构造函数，注入所需的服务和mapper
     * @param authService 认证服务
     * @param userMapper 用户mapper
     */
    public AuthController(AuthService authService, UserMapper userMapper) {
        this.authService = authService;
        this.userMapper = userMapper;

    }

    /**
     * 用户注册接口
     * @param req 注册请求，包含邮箱、密码、昵称
     * @return 注册成功返回token，失败返回错误信息
     */
    @Transactional
    @PostMapping("/register")
    @Log(operation = "注册", target = "用户")
    public Result register(@Valid @RequestBody RegisterRequest req) {
        log.info("用户注册请求：phone={}, email={}, nickname={}", 
                 req.getPhone(), req.getEmail(), req.getNickname());
        try {
            String token = authService.register(req);
            log.info("用户注册成功：phone={}", req.getPhone());
            return Result.success(token);
        } catch (Exception e) {
            log.error("用户注册失败：phone={}, error={}", req.getPhone(), e.getMessage());
            return Result.error("注册失败：" + e.getMessage());
        }
    }

    /**
     * 用户登录接口
     * @param req 登录请求，包含邮箱和密码
     * @return 登录成功返回token，失败返回错误信息
     */
    @PostMapping("/login")
   
    public Result login(@Valid @RequestBody LoginRequest req) {
        log.info("用户登录请求：phone={}", req.getPhone());
        try {
            String token = authService.login(req);
            log.info("用户登录成功：phone={}", req.getPhone());
            return Result.success(token);
        } catch (Exception e) {
            log.error("用户登录失败：phone={}, error={}", req.getPhone(), e.getMessage());
            return Result.error("登录失败：" + e.getMessage());
        }
    }

    /**
     * 获取当前登录用户信息接口
     * @return 成功返回用户信息，未登录返回错误信息
     */
    @GetMapping("/me")
    public Result me() {
        log.info("获取当前登录用户信息请求");
        Long uid = SecurityUtils.currentUserId();
        if (uid == null) {
            log.info("获取当前登录用户信息失败：未登录");
            return Result.error("未登录");
        }
        User user = userMapper.selectById(uid);
        log.info("获取当前登录用户信息成功：userId={}, nickname={}, studentId={}, qq={}, email={}", uid, user != null ? user.getNickname() : null, user != null ? user.getStudentId() : null, user != null ? user.getQq() : null, user != null ? user.getEmail() : null);
        return Result.success(user);
    }

    /**
     * 更新用户个人信息接口
     * @param userInfo 用户信息，包含昵称、手机号、学号、邮箱、QQ号
     * @return 成功返回更新后的用户信息，失败返回错误信息
     */
    @PutMapping("/profile")
    @Log(operation = "更新个人信息", target = "用户")
    public Result updateProfile(@RequestBody User userInfo) {
        log.info("更新用户个人信息请求：userId={}, nickname={}, phone={}, avatar={}", 
                 SecurityUtils.currentUserId(), userInfo.getNickname(), userInfo.getPhone(), userInfo.getAvatar());
        Long uid = SecurityUtils.currentUserId();
        if (uid == null) {
            log.info("更新用户个人信息失败：未登录");
            return Result.error("未登录");
        }
        
        // 获取当前用户信息
        User user = userMapper.selectById(uid);
        if (user == null) {
            log.info("更新用户个人信息失败：用户不存在，userId={}", uid);
            return Result.error("用户不存在");
        }
        
        log.info("当前用户信息：id={}, nickname={}, avatar={}", user.getId(), user.getNickname(), user.getAvatar());
        
        // 更新用户信息
        if (userInfo.getNickname() != null) {
            user.setNickname(userInfo.getNickname());
            log.info("更新昵称：{}", userInfo.getNickname());
        }
        if (userInfo.getPhone() != null) {
            user.setPhone(userInfo.getPhone());
            log.info("更新手机号：{}", userInfo.getPhone());
        }
        if (userInfo.getEmail() != null) {
            // 邮箱格式校验
            String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
            if (!userInfo.getEmail().matches(emailRegex)) {
                log.info("邮箱格式不正确：{}", userInfo.getEmail());
                return Result.error("邮箱格式不正确");
            }
            user.setEmail(userInfo.getEmail());
            log.info("更新邮箱：{}", userInfo.getEmail());
        }
        if (userInfo.getStudentId() != null) {
            user.setStudentId(userInfo.getStudentId());
            log.info("更新学号：{}", userInfo.getStudentId());
        }
        if (userInfo.getQq() != null) {
            user.setQq(userInfo.getQq());
            log.info("更新QQ：{}", userInfo.getQq());
        }
        // 处理头像更新
        if (userInfo.getAvatar() != null) {
            log.info("更新头像：{}", userInfo.getAvatar());
            user.setAvatar(userInfo.getAvatar());
        }
        
        int result = userMapper.updateById(user);
        log.info("更新数据库结果：{}", result);
        
        // 重新查询用户信息，确保返回最新数据
        User updatedUser = userMapper.selectById(uid);
        log.info("更新后用户信息：id={}, nickname={}, phone={}, email={}, studentId={}, qq={}, avatar={}", 
                 updatedUser.getId(), updatedUser.getNickname(), updatedUser.getPhone(), updatedUser.getEmail(), 
                 updatedUser.getStudentId(), updatedUser.getQq(), updatedUser.getAvatar());
        
        log.info("更新用户个人信息成功：userId={}, nickname={}, phone={}, email={}, studentId={}, qq={}, avatar={}", 
                 uid, updatedUser.getNickname(), updatedUser.getPhone(), updatedUser.getEmail(), 
                 updatedUser.getStudentId(), updatedUser.getQq(), updatedUser.getAvatar());
        return Result.success(updatedUser);
    }
    
    /**
     * 刷新令牌接口，实现自动续期功能
     * @param tokenRequest 包含token字段的请求对象
     * @return 成功返回新令牌，失败返回错误信息
     */
    @PostMapping("/refresh")
    
    public Result refreshToken(@RequestBody TokenRequest tokenRequest) {
        log.info("刷新令牌请求");
        try {
            String newToken = authService.refreshToken(tokenRequest.getToken());
            log.info("令牌刷新成功");
            return Result.success(newToken);
        } catch (Exception e) {
            log.error("令牌刷新失败：error={}", e.getMessage());
            return Result.error("令牌刷新失败：" + e.getMessage());
        }
    }
    
    /**
     * 令牌请求对象
     */
    static class TokenRequest {
        private String token;
        
        public String getToken() {
            return token;
        }
        
        public void setToken(String token) {
            this.token = token;
        }
    }
}