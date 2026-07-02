package com.sca.system;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 系统服务启动类
 * 提供用户、角色、菜单、部门管理
 */
@SpringBootApplication(scanBasePackages = "com.sca")
@EnableDiscoveryClient
@MapperScan("com.sca.system.mapper")
public class SystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(SystemApplication.class, args);
        System.out.println("===== sca-system 系统服务启动成功 =====");
    }
}
