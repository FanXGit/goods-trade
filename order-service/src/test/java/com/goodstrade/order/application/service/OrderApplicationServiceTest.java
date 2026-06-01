package com.goodstrade.order.application.service;

import com.goodstrade.common.api.ApiResponse;
import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.common.exception.ErrorCode;
import com.goodstrade.common.order.OrderStatus;
import com.goodstrade.order.application.command.PlaceOrderCommand;
import com.goodstrade.order.application.dto.OrderDto;
import com.goodstrade.order.domain.model.Order;
import com.goodstrade.order.domain.repository.OrderRepository;
import com.goodstrade.order.infrastructure.client.AccountClient;
import com.goodstrade.order.infrastructure.client.CatalogInventoryClient;
import com.goodstrade.order.infrastructure.idempotency.OrderIdempotencyService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderApplicationServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private CatalogInventoryClient catalogInventoryClient;
    @Mock
    private AccountClient accountClient;
    @Mock
    private OrderIdempotencyService idempotencyService;

    @InjectMocks
    private OrderApplicationService orderApplicationService;

    private PlaceOrderCommand command() {
        PlaceOrderCommand command = new PlaceOrderCommand();
        command.setMerchantId(2L);
        command.setSku("SKU");
        command.setQuantity(1);
        return command;
    }

    private CatalogInventoryClient.ProductResponse product() {
        CatalogInventoryClient.ProductResponse response = new CatalogInventoryClient.ProductResponse();
        response.setSku("SKU");
        response.setPrice(new BigDecimal("10.00"));
        return response;
    }

    @Test
    void placeOrderWithIdempotencyDelegates() {
        when(idempotencyService.execute(eq("key"), any()))
                .thenAnswer(inv -> ((Supplier<OrderDto>) inv.getArgument(1)).get());
        when(catalogInventoryClient.getProduct(2L, "SKU"))
                .thenReturn(ApiResponse.success(product()));
        when(orderRepository.findByIdempotencyKey("key")).thenReturn(Optional.empty());
        when(orderRepository.save(any())).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o = Order.builder()
                    .id(1L)
                    .userId(o.getUserId())
                    .merchantId(o.getMerchantId())
                    .sku(o.getSku())
                    .quantity(o.getQuantity())
                    .unitPrice(o.getUnitPrice())
                    .totalAmount(o.getTotalAmount())
                    .status(o.getStatus())
                    .idempotencyKey(o.getIdempotencyKey())
                    .createdAt(o.getCreatedAt())
                    .updatedAt(o.getUpdatedAt())
                    .build();
            return o;
        });
        when(orderRepository.updateStatus(any())).thenReturn(true);
        OrderDto result = orderApplicationService.placeOrder(1L, command(), "key");
        assertThat(result).isNotNull();
        assertThat(result.getSku()).isEqualTo("SKU");
    }

    @Test
    void placeOrderReturnsExistingByIdempotencyKey() {
        Order existing = Order.builder()
                .id(10L)
                .userId(1L)
                .merchantId(2L)
                .sku("SKU")
                .quantity(1)
                .unitPrice(BigDecimal.TEN)
                .totalAmount(BigDecimal.TEN)
                .status(OrderStatus.PENDING_PAYMENT)
                .idempotencyKey("key")
                .createdAt(java.time.LocalDateTime.now())
                .updatedAt(java.time.LocalDateTime.now())
                .build();
        when(idempotencyService.execute(eq("key"), any()))
                .thenAnswer(inv -> ((Supplier<OrderDto>) inv.getArgument(1)).get());
        when(orderRepository.findByIdempotencyKey("key")).thenReturn(Optional.of(existing));
        OrderDto dto = orderApplicationService.placeOrder(1L, command(), "key");
        assertThat(dto.getSku()).isEqualTo("SKU");
        assertThat(dto.getId()).isEqualTo(10L);
    }

    @Test
    void placeOrderProductNotFound() {
        when(catalogInventoryClient.getProduct(2L, "SKU")).thenReturn(ApiResponse.success(null));
        assertThatThrownBy(() -> orderApplicationService.placeOrder(1L, command(), null))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void placeOrderSuccess() {
        when(catalogInventoryClient.getProduct(2L, "SKU")).thenReturn(ApiResponse.success(product()));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderRepository.updateStatus(any())).thenReturn(true);
        OrderDto dto = orderApplicationService.placeOrder(1L, command(), null);
        assertThat(dto.getSku()).isEqualTo("SKU");
        verify(accountClient).pay(eq(1L), any());
    }

    @Test
    void placeOrderPaymentFailureCompensatesInventory() {
        when(catalogInventoryClient.getProduct(2L, "SKU")).thenReturn(ApiResponse.success(product()));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        doThrow(new RuntimeException("pay failed")).when(accountClient).pay(eq(1L), any());
        when(catalogInventoryClient.increase(eq(2L), any())).thenThrow(new RuntimeException("comp fail"));
        assertThatThrownBy(() -> orderApplicationService.placeOrder(1L, command(), null))
                .isInstanceOf(RuntimeException.class);
        verify(catalogInventoryClient).increase(eq(2L), any());
    }

    @Test
    void placeOrderStatusUpdateFails() {
        when(catalogInventoryClient.getProduct(2L, "SKU")).thenReturn(ApiResponse.success(product()));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderRepository.updateStatus(any())).thenReturn(false);
        assertThatThrownBy(() -> orderApplicationService.placeOrder(1L, command(), null))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo(ErrorCode.INTERNAL_ERROR.getCode());
    }

    @Test
    void getOrderNotFoundOrWrongUser() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> orderApplicationService.getOrder(1L, 1L))
                .isInstanceOf(BusinessException.class);

        Order otherUser = Order.create(2L, 2L, "SKU", 1, BigDecimal.ONE, null);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(otherUser));
        assertThatThrownBy(() -> orderApplicationService.getOrder(1L, 1L))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void listOrders() {
        when(orderRepository.findByUserId(1L))
                .thenReturn(List.of(Order.create(1L, 2L, "SKU", 1, BigDecimal.ONE, null)));
        assertThat(orderApplicationService.listOrders(1L)).hasSize(1);
    }

    @Test
    void cancelOrderSuccess() {
        Order order = Order.create(1L, 2L, "SKU", 1, BigDecimal.ONE, null);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.updateStatus(order)).thenReturn(true);
        assertThat(orderApplicationService.cancelOrder(1L, 1L).getStatus())
                .isEqualTo(OrderStatus.CANCELLED.getDisplayName());
    }

    @Test
    void cancelOrderUpdateFails() {
        Order order = Order.create(1L, 2L, "SKU", 1, BigDecimal.ONE, null);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.updateStatus(order)).thenReturn(false);
        assertThatThrownBy(() -> orderApplicationService.cancelOrder(1L, 1L))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void refundOrderSuccess() {
        Order order = Order.create(1L, 2L, "SKU", 1, BigDecimal.ONE, null);
        order.markPaid();
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.updateStatus(order)).thenReturn(true);
        assertThat(orderApplicationService.refundOrder(1L, 1L).getStatus())
                .isEqualTo(OrderStatus.REFUNDED.getDisplayName());
        verify(accountClient).refund(eq(1L), any());
        verify(catalogInventoryClient).increase(eq(2L), any());
    }

    @Test
    void sumPaidAmountNullReturnsZero() {
        when(orderRepository.sumPaidAmountByMerchantAndDateRange(any(), any(), any())).thenReturn(null);
        assertThat(orderApplicationService.sumPaidAmountForDate(1L, LocalDate.now(), ZoneId.of("Asia/Shanghai")))
                .isEqualByComparingTo("0");
    }

    @Test
    void sumPaidAmountReturnsValue() {
        when(orderRepository.sumPaidAmountByMerchantAndDateRange(any(), any(), any()))
                .thenReturn(new BigDecimal("99.00"));
        assertThat(orderApplicationService.sumPaidAmountForDate(1L, LocalDate.now(), ZoneId.of("Asia/Shanghai")))
                .isEqualByComparingTo("99.00");
    }

    @Test
    void getOrderSuccess() {
        Order order = Order.builder().id(1L).userId(1L).merchantId(2L).sku("SKU").quantity(1)
                .unitPrice(BigDecimal.ONE).totalAmount(BigDecimal.ONE)
                .status(OrderStatus.PAID).createdAt(java.time.LocalDateTime.now())
                .updatedAt(java.time.LocalDateTime.now()).build();
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        assertThat(orderApplicationService.getOrder(1L, 1L).getId()).isEqualTo(1L);
    }

    @Test
    void refundOrderUpdateFails() {
        Order order = Order.create(1L, 2L, "SKU", 1, BigDecimal.ONE, null);
        order.markPaid();
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.updateStatus(order)).thenReturn(false);
        assertThatThrownBy(() -> orderApplicationService.refundOrder(1L, 1L))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void placeOrderPaymentFailureCompensatesBestEffort() {
        when(catalogInventoryClient.getProduct(2L, "SKU")).thenReturn(ApiResponse.success(product()));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        doThrow(new RuntimeException("pay failed")).when(accountClient).pay(eq(1L), any());
        assertThatThrownBy(() -> orderApplicationService.placeOrder(1L, command(), null))
                .isInstanceOf(RuntimeException.class);
        verify(catalogInventoryClient).increase(eq(2L), any());
    }
}
