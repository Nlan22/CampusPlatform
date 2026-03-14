package com.campus.sh.util;

import com.aliyun.oss.ClientBuilderConfiguration;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.auth.CredentialsProviderFactory;
import com.aliyun.oss.common.auth.DefaultCredentialProvider;
import com.aliyun.oss.common.comm.SignVersion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;


@Component
public class AliyunOSSOperator {
    @Autowired
    private AliyunOSSProperties aliyunOSSProperties;

    public String upload(byte[] content, String originalFilename, String fileType, String username) throws Exception {
        // 从aliyunproperties中获取参数
        String endpoint = aliyunOSSProperties.getEndpoint();
        String bucketName = aliyunOSSProperties.getBucket();
        String accessKeyId = aliyunOSSProperties.getAccessKeyId();
        String accessKeySecret = aliyunOSSProperties.getAccessKeySecret();

        // 填写Object完整路径，例如202406/1.png。Object完整路径中不能包含Bucket名称。
        // 获取当前系统日期的字符串,格式为 yyyy/MM/dd
        String year = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy"));
        String month = LocalDate.now().format(DateTimeFormatter.ofPattern("MM"));
        String day = LocalDate.now().format(DateTimeFormatter.ofPattern("dd"));
        
        // 获取文件扩展名
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        
        // 生成文件名：number.jpg，这里简化处理，使用UUID作为唯一标识
        String fileName = UUID.randomUUID() + extension;
        
        String objectName = "";

        // 根据文件类型生成不同的存储路径
        if ("goods".equals(fileType)) {
            // 商品图片存储路径规则：goods文件夹下按日期分级存储（格式：goods/YYYY/MM/DD/用户名/图片文件）
            objectName = "goods/" + year + "/" + month + "/" + day + "/" + (username != null ? username : "unknown") + "/" + fileName;
        } else if ("avatar".equals(fileType)) {
            // 用户头像存储路径规则：按时间分级存储（格式：chs/YYYY/MM/DD/用户名/图片文件）
            objectName = "chs/" + year + "/" + month + "/" + day + "/" + (username != null ? username : "unknown") + "/" + fileName;
        } else {
            // 默认存储路径
            objectName = aliyunOSSProperties.getDir() + year + "/" + month + "/" + day + "/" + fileName;
        }

        // 创建OSSClient实例。
        OSS ossClient = new OSSClientBuilder()
                .build(endpoint, accessKeyId, accessKeySecret);

        try {
            ossClient.putObject(bucketName, objectName, new ByteArrayInputStream(content));
        } finally {
            ossClient.shutdown();
        }

        // 构建正确的OSS访问URL
        String endpointHost = endpoint.split("//")[1];
        String url = "https://" + bucketName + "." + endpointHost + "/" + objectName;

        return url;
    }

    // 保留原有方法，确保兼容性
    public String upload(byte[] content, String originalFilename) throws Exception {
        return upload(content, originalFilename, "default", null);
    }

    public void delete(String objectName) throws Exception {
        // 从aliyunproperties中获取参数
        String endpoint = aliyunOSSProperties.getEndpoint();
        String bucketName = aliyunOSSProperties.getBucket();
        String accessKeyId = aliyunOSSProperties.getAccessKeyId();
        String accessKeySecret = aliyunOSSProperties.getAccessKeySecret();

        // 创建OSSClient实例。
        OSS ossClient = new OSSClientBuilder()
                .build(endpoint, accessKeyId, accessKeySecret);

        try {
            // 删除文件
            ossClient.deleteObject(bucketName, objectName);
        } finally {
            ossClient.shutdown();
        }
    }
}