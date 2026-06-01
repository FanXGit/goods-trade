package com.goodstrade.cataloginventory.application.dto;

import com.goodstrade.cataloginventory.catalog.domain.model.Product;
import com.goodstrade.cataloginventory.inventory.domain.model.Inventory;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class ProductDto {

    private final String sku;
    private final String name;
    private final BigDecimal price;
    private final int quantity;

    public static ProductDto from(Product product, Inventory inventory) {
        return ProductDto.builder()
                .sku(product.getSku())
                .name(product.getName())
                .price(product.getPrice())
                .quantity(inventory == null ? 0 : inventory.getQuantity())
                .build();
    }
}
