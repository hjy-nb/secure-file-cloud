package com.yao.file.gateway;

import com.yao.file.utils.logger.GetLogger;
import org.slf4j.Logger;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

/**
 * 启动器类
 */
@SpringBootApplication(scanBasePackages = "com.yao.file.gateway"
                       , exclude = {DataSourceAutoConfiguration.class})     //utils中引入了mp，那Spring Boot 的 DataSourceAutoConfiguration 被触发
public class GateRun {
    private static final Logger B_LOGGER = GetLogger.getBusinessLogger();
    public static void main(String[] args) {
        B_LOGGER.info("gate服务启动");

        SpringApplication.run(GateRun.class, args);
    }
}
