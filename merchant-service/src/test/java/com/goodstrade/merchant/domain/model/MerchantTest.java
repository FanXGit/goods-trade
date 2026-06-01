package com.goodstrade.merchant.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MerchantTest {

    @Test
    void createSetsNameAndCreatedAt() {
        Merchant merchant = Merchant.create("Shop A");
        assertThat(merchant.getName()).isEqualTo("Shop A");
        assertThat(merchant.getCreatedAt()).isNotNull();
    }
}
