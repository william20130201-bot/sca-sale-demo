package com.sca.product;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 商品服务启动类
 * 提供商品、分类管理
 */
@SpringBootApplication(scanBasePackages = "com.sca")
@EnableDiscoveryClient
@MapperScan("com.sca.product.mapper")
public class ProductApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductApplication.class, args);
        System.out.println("===== sca-product 商品服务启动成功 =====");
    }
}
