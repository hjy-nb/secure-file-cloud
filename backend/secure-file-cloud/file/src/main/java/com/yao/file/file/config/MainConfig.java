package com.yao.file.file.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.cache.transaction.TransactionAwareCacheManagerProxy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.ser.std.ToStringSerializer;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 配置类
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity       // 启用方法注解
public class MainConfig {
    private final LoginFilterConfig loginFilterConfig;

    public MainConfig(LoginFilterConfig loginFilterConfig) {
        this.loginFilterConfig = loginFilterConfig;
    }

    //Long转字符串
    @Bean
    public SimpleModule longToStringModule() {
        SimpleModule module = new SimpleModule();
        module.addSerializer(Long.class, ToStringSerializer.instance);
        module.addSerializer(Long.TYPE, ToStringSerializer.instance);
        return module;
    }

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager();
        manager.setCaffeine(Caffeine.newBuilder()
                .maximumSize(10_000)
                .expireAfterWrite(Duration.ofMinutes(10))
                .recordStats());
        // manager.setAllowNullValues(false); // Caffeine 默认不支持 null，注意
        return new TransactionAwareCacheManagerProxy(manager);
    }

    @Bean
    public ExecutorService executorService() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }

    // mp分页插件
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));

        return interceptor;
    }

    // 安全过滤器链
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception{
        http.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth->auth
                        .anyRequest()  // 其他请求都需要认证
                        .authenticated())
                .logout(AbstractHttpConfigurer::disable)  // 禁用登出
                .formLogin(AbstractHttpConfigurer::disable)  // 禁用表单登录
                .sessionManagement(session->session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))  // 禁用session
                .httpBasic(AbstractHttpConfigurer::disable)  // 禁用httpBasic
                .rememberMe(AbstractHttpConfigurer::disable)  // 禁用记住我
                .addFilterBefore(loginFilterConfig, UsernamePasswordAuthenticationFilter.class)  // 添加登录过滤器
                .exceptionHandling(ex->ex
                        .authenticationEntryPoint((request, response, authException)->{  //接收登录失败异常
                            response.setContentType("application/json");  // 返回json
                            response.setStatus(401);  // 状态码
                            response.getWriter().write("{\"code\":\"401\",\"message\":\"用户未登录\"}");  // 返回信息
                        })
                        .accessDeniedHandler((request, response, accessDeniedException)->{
                            response.setContentType("application/json");
                            response.setStatus(403); // 状态码
                            response.getWriter().write("{\"code\":\"403\",\"message\":\"用户无权限\"}");
                        }));

        return http.build();
    }
}
