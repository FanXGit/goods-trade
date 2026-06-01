package com.goodstrade.merchant.application.dto;

import com.goodstrade.merchant.domain.model.Merchant;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class MerchantDtoTest {

    @Test
    void fromMapsFields() {
        Merchant merchant = Merchant.builder()
                .id(2L)
                .name("Shop")
                .createdAt(LocalDateTime.now())
                .build();
        MerchantDto dto = MerchantDto.from(merchant);
        assertThat(dto.getId()).isEqualTo(2L);
        assertThat(dto.getName()).isEqualTo("Shop");
    }
}
