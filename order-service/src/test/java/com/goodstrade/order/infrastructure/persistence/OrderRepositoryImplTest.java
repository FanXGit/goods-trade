package com.goodstrade.order.infrastructure.persistence;

import com.goodstrade.order.domain.model.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderRepositoryImplTest {

    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OrderRepositoryImpl orderRepository;

    @Test
    void allOperations() {
        Order order = Order.create(1L, 2L, "SKU", 1, BigDecimal.ONE, "key");
        assertThat(orderRepository.save(order)).isSameAs(order);
        verify(orderMapper).insert(order);

        when(orderMapper.findById(1L)).thenReturn(order);
        assertThat(orderRepository.findById(1L)).contains(order);

        when(orderMapper.findByIdempotencyKey("key")).thenReturn(order);
        assertThat(orderRepository.findByIdempotencyKey("key")).contains(order);

        when(orderMapper.findByUserId(1L)).thenReturn(List.of(order));
        assertThat(orderRepository.findByUserId(1L)).hasSize(1);

        when(orderMapper.updateStatus(order)).thenReturn(1);
        assertThat(orderRepository.updateStatus(order)).isTrue();

        LocalDateTime start = LocalDateTime.now().minusDays(1);
        LocalDateTime end = LocalDateTime.now().plusDays(1);
        when(orderMapper.sumPaidAmountByMerchantAndDateRange(2L, start, end)).thenReturn(BigDecimal.TEN);
        assertThat(orderRepository.sumPaidAmountByMerchantAndDateRange(2L, start, end))
                .isEqualByComparingTo("10");
    }
}
