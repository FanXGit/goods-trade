package com.goodstrade.common.order;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OrderStatusTest {

    @Test
    void displayName() {
        assertThat(OrderStatus.toDisplayName("PAID")).isEqualTo("已支付");
        assertThat(OrderStatus.PENDING_PAYMENT.getDisplayName()).isEqualTo("待支付");
    }
}
