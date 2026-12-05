package com.yao.file.file.config;

import com.yao.file.utils.enums.NumConstant;
import com.yao.file.utils.logger.GetLogger;
import jakarta.annotation.Nonnull;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * 基于security的请求拦截器配置
 */
@Component
public class LoginFilterConfig extends OncePerRequestFilter{
    private static final Logger B_LOGGER = GetLogger.getBusinessLogger();

/**
 * 登录过滤器实现类
 * 通过从请求头中获取的ID进行身份验证
 * 继承自OncePerRequestFilter，确保每个请求只过滤一次
 */
    //用geteway放入的id判断
@Override
protected void doFilterInternal(@Nonnull HttpServletRequest request, @Nonnull HttpServletResponse response, @Nonnull FilterChain filterChain) throws ServletException, IOException {
    B_LOGGER.info("进入登录过滤器");

    //认证工作由gateway完成

    //以下为需要权限验证时的准备工作
    String id = request.getHeader(NumConstant.T_ID);

    if(StringUtils.hasText(id)){
        String role = request.getHeader(NumConstant.T_ROLE);

        //转为权限数组
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(role);

        SecurityContextHolder.getContext().
                setAuthentication(new UsernamePasswordAuthenticationToken(id, null, List.of(authority))); //第一个参数表登录对象，第二个参数表登录凭证，第三个参数表权限数组
    }

    try {
        filterChain.doFilter(request, response);
    } finally {
        SecurityContextHolder.clearContext();
    }
}
}
