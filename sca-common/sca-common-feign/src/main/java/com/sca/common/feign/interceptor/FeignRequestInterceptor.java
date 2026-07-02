package com.sca.common.feign.interceptor;

import com.sca.common.core.utils.Constants;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * Feign 请求拦截器
 * 在服务间调用时，将当前请求的 token 透传到下游服务
 */
@Component
public class FeignRequestInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate requestTemplate) {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return;
        }
        HttpServletRequest request = attributes.getRequest();
        String token = request.getHeader(Constants.TOKEN_HEADER);
        if (token != null && !token.isEmpty()) {
            // 透传 token 到下游服务
            requestTemplate.header(Constants.TOKEN_HEADER, token);
        }
    }
}
