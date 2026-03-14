package com.campus.sh;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;

@ServletComponentScan
@SpringBootApplication
@MapperScan("com.campus.sh.mapper")
public class CampusShPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusShPlatformApplication.class, args);
    }
}
