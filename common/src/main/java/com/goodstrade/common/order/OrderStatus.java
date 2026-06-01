package com.goodstrade.common.order;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum OrderStatus {

    PENDING_PAYMENT("待支付"),
    PAID("已支付"),
    CANCELLED("已取消"),
    REFUNDED("已退款");

    private final String displayName;

    public static String toDisplayName(String statusCode) {
        return OrderStatus.valueOf(statusCode).getDisplayName();
    }
}
