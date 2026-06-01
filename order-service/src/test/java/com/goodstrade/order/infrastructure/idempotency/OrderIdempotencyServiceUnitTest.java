package com.goodstrade.order.infrastructure.idempotency;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.order.application.dto.OrderDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderIdempotencyServiceUnitTest {

    @Mock
    private StringRedisTemplate redisTemplate;
    @Mock
    private ValueOperations<String, String> valueOperations;
    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private OrderIdempotencyService service;

    @Test
    void executeUsesCache() throws Exception {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        OrderDto cached = OrderDto.builder().id(1L).sku("S").quantity(1)
                .unitPrice(BigDecimal.ONE).totalAmount(BigDecimal.ONE).status("s").build();
        when(valueOperations.get("order:idempotency:k")).thenReturn("cached");
        when(objectMapper.readValue("cached", OrderDto.class)).thenReturn(cached);
        assertThat(service.execute("k", () -> OrderDto.builder().id(2L).sku("X").quantity(1)
                .unitPrice(BigDecimal.ONE).totalAmount(BigDecimal.ONE).status("x").build()).getId()).isEqualTo(1L);
    }

    @Test
    void executeStoresResult() throws Exception {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(anyString())).thenReturn(null);
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");
        OrderDto dto = OrderDto.builder().id(1L).sku("S").quantity(1)
                .unitPrice(BigDecimal.ONE).totalAmount(BigDecimal.ONE).status("s").build();
        assertThat(service.execute("new", () -> dto).getId()).isEqualTo(1L);
        verify(valueOperations).set(startsWith("order:idempotency:"), eq("{}"), any());
    }

    @Test
    void executeThrowsOnCorruptCache() throws Exception {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("order:idempotency:bad")).thenReturn("{");
        when(objectMapper.readValue("{", OrderDto.class)).thenThrow(new JsonProcessingException("bad") {});
        assertThatThrownBy(() -> service.execute("bad", () -> OrderDto.builder().id(1L).sku("S").quantity(1)
                .unitPrice(BigDecimal.ONE).totalAmount(BigDecimal.ONE).status("s").build()))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void executeThrowsOnWriteFailure() throws Exception {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(anyString())).thenReturn(null);
        when(objectMapper.writeValueAsString(any())).thenThrow(new JsonProcessingException("bad") {});
        assertThatThrownBy(() -> service.execute("write-fail", () -> OrderDto.builder().id(1L).sku("S").quantity(1)
                .unitPrice(BigDecimal.ONE).totalAmount(BigDecimal.ONE).status("s").build()))
                .isInstanceOf(BusinessException.class);
    }
}
