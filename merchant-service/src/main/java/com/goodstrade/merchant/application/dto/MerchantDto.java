package com.goodstrade.merchant.application.dto;

import com.goodstrade.merchant.domain.model.Merchant;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class MerchantDto {

    private final Long id;
    private final String name;
    private final LocalDateTime createdAt;

    public static MerchantDto from(Merchant merchant) {
        return MerchantDto.builder()
                .id(merchant.getId())
                .name(merchant.getName())
                .createdAt(merchant.getCreatedAt())
                .build();
    }
}
