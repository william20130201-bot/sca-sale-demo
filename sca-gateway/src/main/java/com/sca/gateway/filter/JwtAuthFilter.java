package com.sca.gateway.filter;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.sca.common.core.result.R;
import com.sca.common.core.utils.Constants;
import com.sca.common.core.utils.JwtUtils;
import com.sca.gateway.config.IgnoreWhiteProperties;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 全局鉴权过滤器
 * 网关统一校验 token，校验通过后将用户信息透传到下游服务
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    private final IgnoreWhiteProperties ignoreWhiteProperties;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        // 1. 白名单路径直接放行
        if (isWhitelisted(path)) {
            return chain.filter(exchange);
        }

        // 2. 从请求头获取 token
        String token = exchange.getRequest().getHeaders().getFirst(Constants.TOKEN_HEADER);
        if (StrUtil.isNotBlank(token) && token.startsWith(Constants.TOKEN_PREFIX)) {
            token = token.substring(Constants.TOKEN_PREFIX.length());
        }

        // 3. token 为空则未登录
        if (StrUtil.isBlank(token)) {
            return unauthorizedResponse(exchange, "未登录或登录已过期");
        }

        // 4. 校验 token 并透传用户信息
        try {
            Claims claims = JwtUtils.parseToken(token);
            // 检查是否过期
            if (claims.getExpiration().before(new Date())) {
                return unauthorizedResponse(exchange, "Token已过期，请重新登录");
            }
            // 把用户ID、用户名放到请求头，传递给下游服务
            String userId = String.valueOf(claims.get("userId"));
            String username = claims.get("username", String.class);
            ServerHttpRequest request = exchange.getRequest().mutate()
                    .header(Constants.HEADER_USER_ID, userId)
                    .header(Constants.HEADER_USERNAME, username)
                    .build();
            return chain.filter(exchange.mutate().request(request).build());
        } catch (Exception e) {
            log.error("Token校验失败: {}", e.getMessage());
            return unauthorizedResponse(exchange, "Token无效");
        }
    }

    /**
     * 判断请求路径是否在白名单中
     */
    private boolean isWhitelisted(String path) {
        for (String pattern : ignoreWhiteProperties.getWhites()) {
            if (path.matches(pattern.replace("**", ".*"))) {
                return true;
            }
        }
        return false;
    }

    /**
     * 返回 401 未授权响应
     */
    private Mono<Void> unauthorizedResponse(ServerWebExchange exchange, String msg) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
        String body = JSONUtil.toJsonStr(R.fail(401, msg));
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        // 优先级，数值越小优先级越高
        return -100;
    }
}
