package com.goodstrade.order.interfaces.rest;

import com.goodstrade.order.application.command.PlaceOrderCommand;
import com.goodstrade.order.application.dto.OrderDto;
import com.goodstrade.order.application.service.OrderApplicationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    @Mock
    private OrderApplicationService orderApplicationService;

    @InjectMocks
    private OrderController orderController;

    @Test
    void orderEndpoints() {
        OrderDto dto = OrderDto.builder().id(1L).sku("SKU").quantity(1)
                .unitPrice(BigDecimal.TEN).totalAmount(BigDecimal.TEN).status("待支付").build();
        PlaceOrderCommand command = new PlaceOrderCommand();
        command.setMerchantId(2L);
        command.setSku("SKU");
        command.setQuantity(1);

        when(orderApplicationService.placeOrder(eq(1L), any(), eq("idem"))).thenReturn(dto);
        assertThat(orderController.placeOrder(1L, command, "idem").getData().getId()).isEqualTo(1L);

        when(orderApplicationService.listOrders(1L)).thenReturn(List.of(dto));
        assertThat(orderController.listOrders(1L).getData()).hasSize(1);

        when(orderApplicationService.getOrder(1L, 1L)).thenReturn(dto);
        assertThat(orderController.getOrder(1L, 1L).getData().getSku()).isEqualTo("SKU");

        when(orderApplicationService.cancelOrder(1L, 1L)).thenReturn(dto);
        assertThat(orderController.cancelOrder(1L, 1L).getData().getId()).isEqualTo(1L);

        when(orderApplicationService.refundOrder(1L, 1L)).thenReturn(dto);
        assertThat(orderController.refundOrder(1L, 1L).getData().getId()).isEqualTo(1L);
    }
}
