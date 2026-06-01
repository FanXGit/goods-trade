package com.goodstrade.cataloginventory.application.dto;

import com.goodstrade.cataloginventory.catalog.domain.model.Product;
import com.goodstrade.cataloginventory.inventory.domain.model.Inventory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ProductDtoTest {

    @Test
    void fromWithInventory() {
        Product product = Product.create(1L, "SKU", "Name", new BigDecimal("1.00"));
        Inventory inventory = Inventory.create(1L, "SKU", 7);
        ProductDto dto = ProductDto.from(product, inventory);
        assertThat(dto.getSku()).isEqualTo("SKU");
        assertThat(dto.getQuantity()).isEqualTo(7);
        assertThat(dto.getPrice()).isEqualByComparingTo("1.00");
    }

    @Test
    void fromWithoutInventoryUsesZeroQuantity() {
        Product product = Product.create(1L, "SKU", "Name", new BigDecimal("2.00"));
        ProductDto dto = ProductDto.from(product, null);
        assertThat(dto.getQuantity()).isZero();
    }

    @Test
    void builderSetsFields() {
        ProductDto dto = ProductDto.builder().sku("S").name("N").price(BigDecimal.TEN).quantity(3).build();
        assertThat(dto.getName()).isEqualTo("N");
        assertThat(dto.getPrice()).isEqualByComparingTo("10");
        assertThat(ProductDto.builder().sku("S").name("N").toString()).contains("N");
    }
}
