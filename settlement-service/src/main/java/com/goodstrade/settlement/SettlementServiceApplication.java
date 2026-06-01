package com.goodstrade.settlement;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.goodstrade.settlement", "com.goodstrade.common"})
@MapperScan("com.goodstrade.settlement.infrastructure.persistence")
@EnableFeignClients(basePackages = "com.goodstrade.settlement.infrastructure.client")
@EnableScheduling
public class SettlementServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SettlementServiceApplication.class, args);
    }
}
