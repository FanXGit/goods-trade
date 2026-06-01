package com.goodstrade.cataloginventory;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.goodstrade.cataloginventory", "com.goodstrade.common"})
@MapperScan("com.goodstrade.cataloginventory.infrastructure.persistence")
public class CatalogInventoryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CatalogInventoryServiceApplication.class, args);
    }
}
