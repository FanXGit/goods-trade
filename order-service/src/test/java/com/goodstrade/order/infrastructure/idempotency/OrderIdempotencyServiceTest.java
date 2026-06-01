package com.goodstrade.order.infrastructure.idempotency;

import com.goodstrade.order.application.dto.OrderDto;
import com.goodstrade.order.support.AbstractIntegrationTest;
import com.goodstrade.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderIdempotencyServiceTest extends AbstractIntegrationTest {

    @Autowired
    private OrderIdempotencyService orderIdempotencyService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Test
    void executeCachesOrderDto() {
        AtomicInteger runs = new AtomicInteger();
        OrderDto dto = OrderDto.builder().id(1L).sku("SKU").quantity(1)
                .unitPrice(BigDecimal.ONE).totalAmount(BigDecimal.ONE).status("已支付").build();
        OrderDto first = orderIdempotencyService.execute("ord-key", () -> {
            runs.incrementAndGet();
            return dto;
        });
        OrderDto second = orderIdempotencyService.execute("ord-key", () -> {
            runs.incrementAndGet();
            return OrderDto.builder().id(2L).sku("X").quantity(1)
                    .unitPrice(BigDecimal.ONE).totalAmount(BigDecimal.ONE).status("x").build();
        });
        assertThat(first.getId()).isEqualTo(1L);
        assertThat(second.getId()).isEqualTo(1L);
        assertThat(runs).hasValue(1);
    }

    @Test
    void executeThrowsOnCorruptCache() {
        redisTemplate.opsForValue().set("order:idempotency:bad", "{");
        assertThatThrownBy(() -> orderIdempotencyService.execute("bad",
                () -> OrderDto.builder().id(1L).sku("S").quantity(1)
                        .unitPrice(BigDecimal.ONE).totalAmount(BigDecimal.ONE).status("s").build()))
                .isInstanceOf(BusinessException.class);
    }
}
