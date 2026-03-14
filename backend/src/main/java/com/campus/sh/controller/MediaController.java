package com.campus.sh.controller;

import com.campus.sh.annotation.Log;
import com.campus.sh.common.Result;
import com.campus.sh.util.AliyunOSSOperator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/media")
public class MediaController {

    private static final Logger log = LoggerFactory.getLogger(MediaController.class);

    @Autowired
    private AliyunOSSOperator aliyunOSSOperator;

    @Value("${oss.endpoint}")
    private String endpoint;
    @Value("${oss.bucket}")
    private String bucket;
    @Value("${oss.dir}")
    private String dir;

    @GetMapping("/oss/policy")
    public Result policy() {
        log.info("获取OSS上传策略请求");
        // 这里简单返回基础信息，实际项目应生成带签名的 policy
        Map<String, String> map = new HashMap<>();
        map.put("endpoint", endpoint);
        map.put("bucket", bucket);
        map.put("dir", dir);
        map.put("placeholder", "请在生产环境生成带签名的直传凭证");
        log.info("获取OSS上传策略成功：endpoint={}, bucket={}", endpoint, bucket);
        return Result.success(map);
    }

    @PostMapping("/upload")
    @Log(operation = "上传文件", target = "媒体文件")
    public Result upload(MultipartFile file, @RequestParam(value = "fileType", defaultValue = "default") String fileType) throws Exception {
        log.info("上传文件请求：{}，大小：{} bytes，类型：{}", file.getOriginalFilename(), file.getSize(), fileType);
        
        // 文件格式验证
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.matches(".*\\.(jpg|jpeg|png|gif|webp)$")) {
            log.error("文件格式不支持：{}", originalFilename);
            return Result.error("文件格式不支持，仅支持jpg、jpeg、png、gif、webp格式");
        }
        
        // 文件大小限制（10MB）
        if (file.getSize() > 10 * 1024 * 1024) {
            log.error("文件大小超过限制：{} bytes", file.getSize());
            return Result.error("文件大小超过限制，最大支持10MB");
        }
        
        if (!file.isEmpty()) {
            // 获取当前登录用户的用户名
            String username = "unknown";
            try {
                username = com.campus.sh.util.SecurityUtils.currentUser().getNickname();
            } catch (Exception e) {
                log.warn("获取用户信息失败，使用默认用户名", e);
            }
            
            String url = aliyunOSSOperator.upload(file.getBytes(), originalFilename, fileType, username);
            log.info("文件上传成功：{} -> {}", originalFilename, url);
            return Result.success(url);
        }
        log.error("文件为空");
        return Result.error("上传失败，文件为空");
    }

    @DeleteMapping("/delete")
    public Result delete(@RequestParam("objectName") String objectName) throws Exception {
        log.info("删除文件请求：{}", objectName);
        aliyunOSSOperator.delete(objectName);
        log.info("文件删除成功：{}", objectName);
        return Result.success();
    }
}
