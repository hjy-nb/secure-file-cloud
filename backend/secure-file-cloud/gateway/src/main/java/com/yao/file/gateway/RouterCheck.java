package com.yao.file.gateway;

import com.yao.file.utils.enums.NumConstant;
import com.yao.file.utils.token.SecretKeyCreate;
import com.yao.file.utils.token.TokenParse;
import io.jsonwebtoken.Claims;
import org.jspecify.annotations.NullMarked;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpCookie;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Set;

/**
 * 路由校验
 */
@Component
@NullMarked
public class RouterCheck implements GlobalFilter, Ordered {
    //先路由检验完后才执行配置文件中路由逻辑
    private final Set<String> whiteList = Set.of(
            "/hjy/file/auth/loginByUsername",
            "/hjy/file/auth/password",
            "/hjy/file/auth/code",
            "/hjy/file/auth/refresh",
            "/hjy/file/auth/loginByPhone"
    );

    private final Set<String> refreshList = Set.of(
            "/hjy/file/auth/avatar"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 白名单获取当前path并判断
        String path = exchange.getRequest().getPath().value();

        System.out.println("执行了路由校验,当前路径为：" + path);

        if (isWhiteList(path)) {
            return chain.filter(exchange);
        }

        String token = "";

        if(isRefreshList(path)){
            HttpCookie httpCookie = exchange.getRequest().getCookies().getFirst(NumConstant.REF_T_NAME);
            
            if(httpCookie != null) token = httpCookie.getValue();
        } else {
            token = exchange.getRequest().getHeaders().getFirst(NumConstant.ACC_T_NAME);
        }

        // 解析token,抛出异常由全局异常处理器处理
        Claims claims = TokenParse.parseToken(token, SecretKeyCreate.createSecretKey());

        Long id= claims.get(NumConstant.T_ID, Long.class);

        String role = claims.get(NumConstant.T_ROLE, String.class);

        return chain.filter(exchange.mutate()
                .request(r -> r.header(NumConstant.T_ID, id.toString()).header(NumConstant.T_ROLE, role))
                .build());
    }

    @Override
    public int getOrder() {
        return -1;
    }

    //判断是否在白名单中
    private boolean isWhiteList(String path) {
        AntPathMatcher matcher= new AntPathMatcher();
        return whiteList.stream().anyMatch(p -> matcher.match(p, path));
    }

    //判断是否在刷新列表中
    private boolean isRefreshList(String path) {
        AntPathMatcher matcher= new AntPathMatcher();
        return refreshList.stream().anyMatch(p -> matcher.match(p, path));
    }
}
