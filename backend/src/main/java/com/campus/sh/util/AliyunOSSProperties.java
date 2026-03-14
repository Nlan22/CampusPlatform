package com.campus.sh.util;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "oss")
public class AliyunOSSProperties {
    private String endpoint;
    private String bucket;
    private String dir;
    private String accessKeyId;
    private String accessKeySecret;
}