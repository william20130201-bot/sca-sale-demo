package com.sca.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 认证服务启动类
 * 负责登录认证、Token 签发与注销
 * scanBasePackages 扫描公共模块的 Bean（Redis、Feign 配置、全局异常等）
 */
@SpringBootApplication(scanBasePackages = "com.sca")
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.sca.api")
public class AuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
        System.out.println("===== sca-auth 认证服务启动成功 =====");
    }
}
