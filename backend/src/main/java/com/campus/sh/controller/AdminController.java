package com.campus.sh.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.sh.common.Result;
import com.campus.sh.entity.Item;
import com.campus.sh.entity.OperationLog;
import com.campus.sh.entity.User;
import com.campus.sh.enums.ItemStatus;
import com.campus.sh.mapper.AdminMapper;
import com.campus.sh.mapper.ItemMapper;
import com.campus.sh.mapper.OperationLogMapper;
import com.campus.sh.mapper.UserMapper;
import com.campus.sh.security.JwtUtil;
import com.campus.sh.service.ItemService;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private static final Logger log = LoggerFactory.getLogger(AdminController.class);
    
    private final ItemMapper itemMapper;
    private final ItemService itemService;
    private final UserMapper userMapper;
    private final AdminMapper adminMapper;
    private final JwtUtil jwtUtil;
    private final OperationLogMapper operationLogMapper;
    private final HttpServletRequest request;
    private final PasswordEncoder passwordEncoder;

    public AdminController(ItemMapper itemMapper, ItemService itemService, UserMapper userMapper, AdminMapper adminMapper, JwtUtil jwtUtil, OperationLogMapper operationLogMapper, HttpServletRequest request, PasswordEncoder passwordEncoder) {
        this.itemMapper = itemMapper;
        this.itemService = itemService;
        this.userMapper = userMapper;
        this.adminMapper = adminMapper;
        this.jwtUtil = jwtUtil;
        this.operationLogMapper = operationLogMapper;
        this.request = request;
        this.passwordEncoder = passwordEncoder;
    }

    // 管理员注册
    @PostMapping("/register")
    @com.campus.sh.annotation.Log(operation = "注册管理员", target = "管理员")
    public Result register(@RequestBody Map<String, String> registerData) {
        String username = registerData.get("username");
        String password = registerData.get("password");
        String nickname = registerData.get("nickname");
        log.info("管理员注册请求：username={}", username);
        
        // 检查用户名是否已存在
        com.campus.sh.entity.Admin existingAdmin = adminMapper.selectOne(new LambdaQueryWrapper<com.campus.sh.entity.Admin>()
                .eq(com.campus.sh.entity.Admin::getUsername, username));
        if (existingAdmin != null) {
            log.info("管理员注册失败：username={}，用户名已存在", username);
            return Result.error("用户名已存在");
        }
        
        // 创建新管理员
        com.campus.sh.entity.Admin admin = new com.campus.sh.entity.Admin();
        admin.setUsername(username);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setNickname(nickname);
        
        // 保存到数据库
        adminMapper.insert(admin);
        log.info("管理员注册成功：username={}", username);
        return Result.success("注册成功");
    }

    // 管理员登录
    @PostMapping("/login")
    public Result login(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");
        log.info("管理员登录请求：username={}", username);
        
        // 超级管理员账号密码验证
        if ("admin".equals(username) && "admin123".equals(password)) {
            Map<String, Object> claims = new HashMap<>();
            claims.put("role", "ADMIN");
            claims.put("username", username);
            claims.put("isSuperAdmin", true);
            String token = jwtUtil.createToken(claims, 30 * 60 * 1000); // 管理员token有效期30分钟
            
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", Map.of("username", username, "role", "ADMIN", "nickname", "超级管理员", "isSuperAdmin", true));
            
            log.info("管理员登录成功：username={}，超级管理员", username);
            return Result.success(data);
        }
        
        // 从数据库查询管理员信息
        com.campus.sh.entity.Admin admin = adminMapper.selectOne(new LambdaQueryWrapper<com.campus.sh.entity.Admin>()
                .eq(com.campus.sh.entity.Admin::getUsername, username));
        
        // 使用密码加密验证
        if (admin != null && passwordEncoder.matches(password, admin.getPasswordHash())) {
            Map<String, Object> claims = new HashMap<>();
            claims.put("role", "ADMIN");
            claims.put("username", admin.getUsername());
            String token = jwtUtil.createToken(claims, 30 * 60 * 1000); // 管理员token有效期30分钟
            
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", Map.of("username", admin.getUsername(), "role", "ADMIN", "nickname", admin.getNickname()));
            
            log.info("管理员登录成功：username={}", admin.getUsername());
            return Result.success(data);
        }
        log.info("管理员登录失败：username={}，用户名或密码错误", username);
        return Result.error("用户名或密码错误");
    }

    // 仪表盘统计
    @GetMapping("/dashboard/stats")
    public Result getDashboardStats() {
        log.info("获取仪表盘统计数据请求");
        Map<String, Object> stats = new HashMap<>();
        
        // 商品总数
        long totalItems = itemMapper.selectCount(null);
        // 待审核商品
        long pendingItems = itemMapper.selectCount(new LambdaQueryWrapper<Item>().eq(Item::getStatus, ItemStatus.PENDING));
        // 注册用户总数
        long totalUsers = userMapper.selectCount(null);
        
        stats.put("totalItems", totalItems);
        stats.put("pendingItems", pendingItems);
        stats.put("totalUsers", totalUsers);
        
        log.info("获取仪表盘统计数据成功：totalItems={}, pendingItems={}, totalUsers={}", 
                 totalItems, pendingItems, totalUsers);
        return Result.success(stats);
    }

    // 待审核商品列表
    @GetMapping("/products/pending")
    public Result getPendingProducts(@RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        log.info("获取待审核商品列表请求：page={}, size={}", page, size);
        Page<Item> res = itemMapper.selectPage(Page.of(page, size),
                new LambdaQueryWrapper<Item>().eq(Item::getStatus, ItemStatus.PENDING));
        // 填充图片和卖家信息
        itemService.fillItemRelations(res.getRecords());
        log.info("获取待审核商品列表成功：total={}, current={}", res.getTotal(), res.getCurrent());
        return Result.success(res);
    }

    // 商品审核通过
    @PutMapping("/products/{id}/approve")
    @com.campus.sh.annotation.Log(operation = "商品审核通过", target = "商品")
    public Result approveProduct(@PathVariable Long id) {
        log.info("商品审核通过请求：itemId={}", id);
        itemService.changeStatus(id, ItemStatus.APPROVED, null);
        log.info("商品审核通过成功：itemId={}", id);
        return Result.success("已通过");
    }

    // 商品审核拒绝
    @PutMapping("/products/{id}/reject")
    @com.campus.sh.annotation.Log(operation = "商品审核拒绝", target = "商品")
    public Result rejectProduct(@PathVariable Long id) {
        log.info("商品审核拒绝请求：itemId={}", id);
        itemService.changeStatus(id, ItemStatus.REJECTED, "审核拒绝");
        log.info("商品审核拒绝成功：itemId={}", id);
        return Result.success("已驳回");
    }


    
    // 获取所有用户
    @GetMapping("/users")
    public Result getAllUsers() {
        log.info("获取所有用户列表请求");
        List<User> users = userMapper.selectList(null);
        log.info("获取所有用户列表成功：total={}", users.size());
        return Result.success(users);
    }
    
    // 获取操作日志
    @GetMapping("/logs")
    public Result getOperationLogs(@RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        log.info("获取操作日志请求：page={}, size={}", page, size);
        Page<OperationLog> res = operationLogMapper.selectPage(Page.of(page, size),
                new LambdaQueryWrapper<OperationLog>()
                        .orderByDesc(OperationLog::getCreatedAt));
        log.info("获取操作日志成功：total={}, current={}", res.getTotal(), res.getCurrent());
        return Result.success(res);
    }
}
