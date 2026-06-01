package com.goodstrade.cataloginventory.catalog.domain.model;

import com.goodstrade.common.money.MoneyUtils;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class Product {

    private Long id;
    private Long merchantId;
    private String sku;
    private String name;
    private BigDecimal price;
    private LocalDateTime createdAt;

    public static Product create(Long merchantId, String sku, String name, BigDecimal price) {
        return Product.builder()
                .merchantId(merchantId)
                .sku(sku)
                .name(name)
                .price(MoneyUtils.normalize(price))
                .createdAt(LocalDateTime.now())
                .build();
    }
}
