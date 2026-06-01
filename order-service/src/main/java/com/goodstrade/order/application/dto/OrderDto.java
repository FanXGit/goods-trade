package com.goodstrade.order.application.dto;

import com.goodstrade.common.order.OrderStatus;
import com.goodstrade.order.domain.model.Order;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class OrderDto {

    private final Long id;
    private final Long userId;
    private final Long merchantId;
    private final String sku;
    private final int quantity;
    private final BigDecimal unitPrice;
    private final BigDecimal totalAmount;
    private final String status;
    private final LocalDateTime createdAt;

    public static OrderDto from(Order order) {
        return OrderDto.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .merchantId(order.getMerchantId())
                .sku(order.getSku())
                .quantity(order.getQuantity())
                .unitPrice(order.getUnitPrice())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().getDisplayName())
                .createdAt(order.getCreatedAt())
                .build();
    }
}
