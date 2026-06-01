package com.goodstrade.order.application.dto;

import com.goodstrade.order.domain.model.Order;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class OrderDtoTest {

    @Test
    void fromOrder() {
        Order order = Order.create(1L, 2L, "SKU", 1, new BigDecimal("9.99"), null);
        order.markPaid();
        OrderDto dto = OrderDto.from(order);
        assertThat(dto.getSku()).isEqualTo("SKU");
        assertThat(dto.getStatus()).isEqualTo(order.getStatus().getDisplayName());
    }
}
