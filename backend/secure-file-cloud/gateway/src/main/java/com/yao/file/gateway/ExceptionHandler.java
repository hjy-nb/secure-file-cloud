package com.yao.file.gateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yao.file.utils.logger.GetLogger;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.annotation.Nonnull;
import org.slf4j.Logger;
import org.springframework.boot.webflux.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.security.SignatureException;
import java.util.Map;

/**
 * 全局异常处理器
 */
@Component
@Order(-2)       // 设置优先级为-2，确保在默认异常处理器（-1）之前执行
public class ExceptionHandler implements ErrorWebExceptionHandler {
    private static final Logger E_LOGGER= GetLogger.getErrorLogger();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 处理认证异常的方法
     * @param exchange 当前的ServerWebExchange对象，包含请求和响应信息
     * @param throwable 捕获到的异常对象
     * @return Mono<Void> 表示异步操作的完成
     */
    @Override
    @Nonnull
    public Mono<Void> handle(@Nonnull ServerWebExchange exchange, @Nonnull Throwable throwable) {
        // 定义错误信息变量
        String massage;

        // 使用日志记录器记录token认证失败的错误信息
        E_LOGGER.error(String.valueOf(throwable));

        // 根据异常类型设置不同的错误信息
        massage = switch (throwable) {
            // Token签名异常
            case SignatureException signatureException -> "Token签名无效";
            // Token过期异常
            case ExpiredJwtException expiredJwtException -> "Token已过期";
            // Token格式异常
            case MalformedJwtException malformedJwtException -> "Token格式错误";
            // 其他JWT异常
            case JwtException jwtException -> "Token无效";
            // 默认异常处理
            default -> "Token认证失败";
        };

        // 设置响应状态码为401未授权
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        // 设置响应内容类型为JSON，并指定UTF-8编码
        exchange.getResponse().getHeaders().setContentType(MediaType.valueOf("application/json;charset=UTF-8"));

        // 用于存储响应字节数组
        byte[] bytes;
        try {
            // 将错误信息转换为JSON格式的字节数组
            bytes = objectMapper.writeValueAsBytes(Map.of(
                    "code", 401,
                    "message", massage
            ));
        } catch (Exception e) {
            // 如果转换失败，使用默认的错误信息字节数组
            bytes = "{\"code\":401,\"message\":\"Token认证失败\"}".getBytes(StandardCharsets.UTF_8);
        }

        // 创建数据缓冲区
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);

        // 将响应写入并返回Mono<Void>表示操作完成
        return exchange.getResponse().writeWith(Mono.just(buffer));

    }
}
