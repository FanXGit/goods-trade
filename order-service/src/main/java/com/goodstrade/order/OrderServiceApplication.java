package com.goodstrade.order;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {"com.goodstrade.order", "com.goodstrade.common"})
@MapperScan("com.goodstrade.order.infrastructure.persistence")
@EnableFeignClients(basePackages = "com.goodstrade.order.infrastructure.client")
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
