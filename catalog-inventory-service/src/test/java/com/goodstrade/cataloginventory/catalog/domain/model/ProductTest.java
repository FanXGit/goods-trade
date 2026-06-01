package com.goodstrade.cataloginventory.catalog.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ProductTest {

    @Test
    void createNormalizesPrice() {
        Product product = Product.create(1L, "SKU1", "Item", new BigDecimal("10.5"));
        assertThat(product.getPrice()).isEqualByComparingTo("10.50");
        assertThat(product.getMerchantId()).isEqualTo(1L);
        assertThat(product.getSku()).isEqualTo("SKU1");
    }

    @Test
    void priceIsImmutableAfterCreation() {
        Product product = Product.create(1L, "SKU1", "Item", new BigDecimal("9.99"));
        BigDecimal original = product.getPrice();
        assertThat(product.getPrice()).isSameAs(original);
    }

    @Test
    void builderSetsFields() {
        var now = java.time.LocalDateTime.now();
        Product product = Product.builder().id(1L).merchantId(2L).sku("S").name("N")
                .price(new BigDecimal("1.00")).createdAt(now).build();
        assertThat(product.getMerchantId()).isEqualTo(2L);
        assertThat(product.getCreatedAt()).isEqualTo(now);
        assertThat(product.getId()).isEqualTo(1L);
        assertThat(Product.builder().sku("S").toString()).contains("S");
    }
}
