package com.campus.sh.controller;

import com.campus.sh.common.Result;
import com.campus.sh.entity.User;
import com.campus.sh.mapper.UserMapper;
import com.campus.sh.util.AliyunOSSOperator;
import com.campus.sh.util.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/verification")
public class VerificationController {

    private static final Logger log = LoggerFactory.getLogger(VerificationController.class);
    private final UserMapper userMapper;
    private final AliyunOSSOperator aliyunOSSOperator;

    public VerificationController(UserMapper userMapper, AliyunOSSOperator aliyunOSSOperator) {
        this.userMapper = userMapper;
        this.aliyunOSSOperator = aliyunOSSOperator;
    }

    @PostMapping("/student")
    @com.campus.sh.annotation.Log(operation = "提交学生身份认证", target = "用户")
    public Result submitStudentVerification(@RequestParam("studentId") String studentId, @RequestParam("file") MultipartFile file) throws Exception {
        log.info("提交学生身份认证请求：studentId={}", studentId);
        Long uid = SecurityUtils.currentUserId();
        if (uid == null) {
            log.info("提交学生身份认证失败：未登录");
            return Result.error("未登录");
        }

        User user = userMapper.selectById(uid);
        if (user == null) {
            log.info("提交学生身份认证失败：用户不存在，userId={}", uid);
            return Result.error("用户不存在");
        }

        // 上传认证材料
        String docUrl = aliyunOSSOperator.upload(file.getBytes(), file.getOriginalFilename());

        // 更新用户认证信息
        user.setStudentId(studentId);
        user.setStudentIdVerified(0); // 0-待审核
        user.setVerificationDocUrl(docUrl);
        userMapper.updateById(user);

        // 发送通知功能已移除

        log.info("提交学生身份认证成功：userId={}, studentId={}", uid, studentId);
        return Result.success("认证申请已提交，正在审核中");
    }

    @GetMapping("/status")
    public Result getVerificationStatus() {
        log.info("查询认证状态请求");
        Long uid = SecurityUtils.currentUserId();
        if (uid == null) {
            log.info("查询认证状态失败：未登录");
            return Result.error("未登录");
        }

        User user = userMapper.selectById(uid);
        if (user == null) {
            log.info("查询认证状态失败：用户不存在，userId={}", uid);
            return Result.error("用户不存在");
        }

        log.info("查询认证状态成功：userId={}, status={}", uid, user.getStudentIdVerified());
        return Result.success(user.getStudentIdVerified());
    }
}
