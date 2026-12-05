package com.yao.file.auth;

import com.yao.file.utils.logger.GetLogger;
import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * 启动器类
 */
@SpringBootApplication(scanBasePackages = "com.yao.file.auth")
@MapperScan(basePackages = "com.yao.file.auth.service")
@EnableCaching
public class AuthRun {
    private static final Logger B_LOGGER = GetLogger.getBusinessLogger();
    public static void main(String[] args) {
        B_LOGGER.info("auth服务启动");

        SpringApplication.run(AuthRun.class, args);
    }
}
