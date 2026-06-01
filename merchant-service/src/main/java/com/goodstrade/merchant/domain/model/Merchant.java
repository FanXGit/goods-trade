package com.goodstrade.merchant.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class Merchant {

    private Long id;
    private String name;
    private LocalDateTime createdAt;

    public static Merchant create(String name) {
        return Merchant.builder()
                .name(name)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
