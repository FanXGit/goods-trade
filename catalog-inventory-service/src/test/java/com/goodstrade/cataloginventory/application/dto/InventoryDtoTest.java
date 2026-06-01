package com.goodstrade.cataloginventory.application.dto;

import com.goodstrade.cataloginventory.inventory.domain.model.Inventory;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InventoryDtoTest {

    @Test
    void fromMapsFields() {
        Inventory inventory = Inventory.builder().sku("SKU").quantity(4).build();
        InventoryDto dto = InventoryDto.from(inventory);
        assertThat(dto.getSku()).isEqualTo("SKU");
        assertThat(dto.getQuantity()).isEqualTo(4);
    }

    @Test
    void builderSetsFields() {
        InventoryDto dto = InventoryDto.builder().sku("S").quantity(9).build();
        assertThat(dto.getSku()).isEqualTo("S");
        assertThat(dto.getQuantity()).isEqualTo(9);
        assertThat(InventoryDto.builder().sku("S").toString()).contains("S");
    }
}
