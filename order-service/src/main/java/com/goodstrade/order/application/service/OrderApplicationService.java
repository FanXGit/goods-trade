package com.goodstrade.order.application.service;

import com.goodstrade.common.api.ApiResponse;
import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.common.exception.ErrorCode;
import com.goodstrade.order.application.command.PlaceOrderCommand;
import com.goodstrade.order.application.dto.OrderDto;
import com.goodstrade.order.domain.model.Order;
import com.goodstrade.order.domain.repository.OrderRepository;
import com.goodstrade.order.infrastructure.client.AccountClient;
import com.goodstrade.order.infrastructure.client.CatalogInventoryClient;
import com.goodstrade.order.infrastructure.idempotency.OrderIdempotencyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderApplicationService {

    private final OrderRepository orderRepository;
    private final CatalogInventoryClient catalogInventoryClient;
    private final AccountClient accountClient;
    private final OrderIdempotencyService idempotencyService;

    @Transactional
    public OrderDto placeOrder(Long userId, PlaceOrderCommand command, String idempotencyKey) {
        if (idempotencyKey != null) {
            return idempotencyService.execute(idempotencyKey, () -> doPlaceOrder(userId, command, idempotencyKey));
        }
        return doPlaceOrder(userId, command, idempotencyKey);
    }

    private OrderDto doPlaceOrder(Long userId, PlaceOrderCommand command, String idempotencyKey) {
        if (idempotencyKey != null) {
            var existing = orderRepository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return OrderDto.from(existing.get());
            }
        }

        ApiResponse<CatalogInventoryClient.ProductResponse> productResponse =
                catalogInventoryClient.getProduct(command.getMerchantId(), command.getSku());
        if (productResponse.getData() == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商品不存在");
        }

        Order order = Order.create(userId, command.getMerchantId(), command.getSku(),
                command.getQuantity(), productResponse.getData().getPrice(), idempotencyKey);
        orderRepository.save(order);

        CatalogInventoryClient.AdjustRequest adjustRequest = new CatalogInventoryClient.AdjustRequest();
        adjustRequest.setSku(command.getSku());
        adjustRequest.setQuantity(command.getQuantity());

        try {
            catalogInventoryClient.decrease(command.getMerchantId(), adjustRequest);

            AccountClient.PaymentRequest paymentRequest = new AccountClient.PaymentRequest();
            paymentRequest.setMerchantId(command.getMerchantId());
            paymentRequest.setOrderId(order.getId());
            paymentRequest.setAmount(order.getTotalAmount());
            accountClient.pay(userId, paymentRequest);

            order.markPaid();
            if (!orderRepository.updateStatus(order)) {
                throw new BusinessException(ErrorCode.INTERNAL_ERROR, "订单状态更新失败");
            }
        } catch (RuntimeException ex) {
            compensateInventory(command, adjustRequest);
            throw ex;
        }

        return OrderDto.from(order);
    }

    private void compensateInventory(PlaceOrderCommand command, CatalogInventoryClient.AdjustRequest adjustRequest) {
        try {
            catalogInventoryClient.increase(command.getMerchantId(), adjustRequest);
        } catch (RuntimeException ignored) {
            // compensation best effort
        }
    }

    @Transactional(readOnly = true)
    public OrderDto getOrder(Long userId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .filter(o -> o.getUserId().equals(userId))
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "订单不存在"));
        return OrderDto.from(order);
    }

    @Transactional(readOnly = true)
    public List<OrderDto> listOrders(Long userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(OrderDto::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderDto cancelOrder(Long userId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .filter(o -> o.getUserId().equals(userId))
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "订单不存在"));
        order.cancel();
        if (!orderRepository.updateStatus(order)) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "订单状态更新失败");
        }
        return OrderDto.from(order);
    }

    @Transactional
    public OrderDto refundOrder(Long userId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .filter(o -> o.getUserId().equals(userId))
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "订单不存在"));

        AccountClient.PaymentRequest paymentRequest = new AccountClient.PaymentRequest();
        paymentRequest.setMerchantId(order.getMerchantId());
        paymentRequest.setOrderId(order.getId());
        paymentRequest.setAmount(order.getTotalAmount());
        accountClient.refund(userId, paymentRequest);

        CatalogInventoryClient.AdjustRequest adjustRequest = new CatalogInventoryClient.AdjustRequest();
        adjustRequest.setSku(order.getSku());
        adjustRequest.setQuantity(order.getQuantity());
        catalogInventoryClient.increase(order.getMerchantId(), adjustRequest);

        order.refund();
        if (!orderRepository.updateStatus(order)) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "订单状态更新失败");
        }
        return OrderDto.from(order);
    }

    @Transactional(readOnly = true)
    public BigDecimal sumPaidAmountForDate(Long merchantId, LocalDate date, ZoneId zoneId) {
        LocalDateTime start = date.atStartOfDay(zoneId).toLocalDateTime();
        LocalDateTime end = date.plusDays(1).atStartOfDay(zoneId).toLocalDateTime();
        BigDecimal sum = orderRepository.sumPaidAmountByMerchantAndDateRange(merchantId, start, end);
        return sum == null ? BigDecimal.ZERO : sum;
    }
}
