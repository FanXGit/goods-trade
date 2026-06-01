package com.goodstrade.cataloginventory.application.dto;

import com.goodstrade.cataloginventory.inventory.domain.model.Inventory;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class InventoryDto {

    private final String sku;
    private final int quantity;

    public static InventoryDto from(Inventory inventory) {
        return InventoryDto.builder()
                .sku(inventory.getSku())
                .quantity(inventory.getQuantity())
                .build();
    }
}
