package com.yao.file.auth.config;

import com.aliyun.dypnsapi20170525.Client;
import com.aliyun.teaopenapi.models.Config;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 阿里云短信认证客户端配置类
 */
@Data
@Configuration
@ConfigurationProperties(prefix="pnvs")
public class ClientConfig {
    private String accessKeyId;
    private String accessKeySecret;
    private String endpoint;

    @Bean
    public Client clientConfigAlisun() throws Exception{
        Config config = new Config()
                .setAccessKeyId(accessKeyId)
                .setAccessKeySecret(accessKeySecret)
                .setEndpoint(endpoint);

        return new Client(config);
    }
}
