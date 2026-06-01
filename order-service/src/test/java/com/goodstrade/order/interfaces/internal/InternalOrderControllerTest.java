package com.goodstrade.order.interfaces.internal;

import com.goodstrade.order.application.service.OrderApplicationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InternalOrderControllerTest {

    @Mock
    private OrderApplicationService orderApplicationService;

    @InjectMocks
    private InternalOrderController controller;

    @Test
    void sumSold() {
        when(orderApplicationService.sumPaidAmountForDate(eq(2L), any(), any()))
                .thenReturn(new BigDecimal("50.00"));
        assertThat(controller.sumSold(2L, LocalDate.of(2024, 1, 1)).getData())
                .isEqualByComparingTo("50.00");
    }
}
