package com.goodstrade.order.domain.model;

import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.common.exception.ErrorCode;
import com.goodstrade.common.order.OrderStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {

    @Test
    void createRejectsInvalidQuantity() {
        assertThatThrownBy(() -> Order.create(1L, 2L, "SKU", 0, BigDecimal.ONE, null))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo(ErrorCode.BAD_REQUEST.getCode());
    }

    @Test
    void createComputesTotal() {
        Order order = Order.create(1L, 2L, "SKU", 2, new BigDecimal("10.00"), "key");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING_PAYMENT);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("20.00");
    }

    @Test
    void markPaidOnlyFromPending() {
        Order order = Order.create(1L, 2L, "SKU", 1, BigDecimal.ONE, null);
        order.markPaid();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
        assertThatThrownBy(order::markPaid).isInstanceOf(BusinessException.class);
    }

    @Test
    void cancelOnlyPending() {
        Order pending = Order.create(1L, 2L, "SKU", 1, BigDecimal.ONE, null);
        pending.cancel();
        assertThat(pending.getStatus()).isEqualTo(OrderStatus.CANCELLED);

        Order paid = Order.create(1L, 2L, "SKU", 1, BigDecimal.ONE, null);
        paid.markPaid();
        assertThatThrownBy(paid::cancel)
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("待支付");
    }

    @Test
    void refundOnlyPaid() {
        Order pending = Order.create(1L, 2L, "SKU", 1, BigDecimal.ONE, null);
        assertThatThrownBy(pending::refund)
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已支付");

        Order paid = Order.create(1L, 2L, "SKU", 1, BigDecimal.ONE, null);
        paid.markPaid();
        paid.refund();
        assertThat(paid.getStatus()).isEqualTo(OrderStatus.REFUNDED);
    }
}
