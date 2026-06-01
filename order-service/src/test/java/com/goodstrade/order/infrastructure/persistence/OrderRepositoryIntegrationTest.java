package com.goodstrade.order.infrastructure.persistence;

import com.goodstrade.common.api.ApiResponse;
import com.goodstrade.common.order.OrderStatus;
import com.goodstrade.order.application.command.PlaceOrderCommand;
import com.goodstrade.order.application.service.OrderApplicationService;
import com.goodstrade.order.domain.model.Order;
import com.goodstrade.order.domain.repository.OrderRepository;
import com.goodstrade.order.infrastructure.client.CatalogInventoryClient;
import com.goodstrade.order.support.AbstractIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class OrderRepositoryIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderApplicationService orderApplicationService;

    @BeforeEach
    void stubClients() {
        CatalogInventoryClient.ProductResponse product = new CatalogInventoryClient.ProductResponse();
        product.setSku("DB-SKU");
        product.setPrice(new BigDecimal("5.00"));
        when(catalogInventoryClient.getProduct(eq(1L), eq("DB-SKU")))
                .thenReturn(ApiResponse.success(product));
        when(catalogInventoryClient.decrease(eq(1L), any()))
                .thenReturn(ApiResponse.success(new CatalogInventoryClient.InventoryResponse()));
        when(accountClient.pay(any(), any())).thenReturn(ApiResponse.success());
    }

    @Test
    void saveFindAndSumPaid() {
        PlaceOrderCommand command = new PlaceOrderCommand();
        command.setMerchantId(1L);
        command.setSku("DB-SKU");
        command.setQuantity(2);
        var placed = orderApplicationService.placeOrder(100L, command, null);
        assertThat(placed.getId()).isNotNull();

        Order found = orderRepository.findById(placed.getId()).orElseThrow();
        assertThat(found.getStatus()).isEqualTo(OrderStatus.PAID);

        LocalDate today = LocalDate.now(ZoneId.of("Asia/Shanghai"));
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();
        assertThat(orderRepository.sumPaidAmountByMerchantAndDateRange(1L, start, end))
                .isEqualByComparingTo("10.00");
    }
}
