package com.sca.inventory;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 库存服务启动类
 * 提供入库、出库、库存查询
 * 通过 Feign 调用商品服务校验商品
 */
@SpringBootApplication(scanBasePackages = "com.sca")
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.sca.api")
@MapperScan("com.sca.inventory.mapper")
public class InventoryApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryApplication.class, args);
        System.out.println("===== sca-inventory 库存服务启动成功 =====");
    }
}
