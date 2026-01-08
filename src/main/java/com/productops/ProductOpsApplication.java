package com.productops;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 产品运营工具平台 - 主启动类
 */
@SpringBootApplication
@EnableTransactionManagement
public class ProductOpsApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductOpsApplication.class, args);
    }
}
