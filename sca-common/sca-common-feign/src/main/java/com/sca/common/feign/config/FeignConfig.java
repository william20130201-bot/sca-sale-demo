package com.sca.common.feign.config;

import feign.Logger;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Feign 配置类
 * 配置 Feign 日志级别
 */
@Configuration
public class FeignConfig {

    @Bean
    Logger.Level feignLoggerLevel() {
        // BASIC：只记录请求方法、URL、响应状态码和执行时间
        return Logger.Level.BASIC;
    }
}
