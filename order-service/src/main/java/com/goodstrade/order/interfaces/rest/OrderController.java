package com.goodstrade.order.interfaces.rest;

import com.goodstrade.common.api.ApiResponse;
import com.goodstrade.order.application.command.PlaceOrderCommand;
import com.goodstrade.order.application.dto.OrderDto;
import com.goodstrade.order.application.service.OrderApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users/{userId}/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderApplicationService orderApplicationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<OrderDto> placeOrder(@PathVariable Long userId,
                                              @Valid @RequestBody PlaceOrderCommand command,
                                              @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        return ApiResponse.success(orderApplicationService.placeOrder(userId, command, idempotencyKey));
    }

    @GetMapping
    public ApiResponse<List<OrderDto>> listOrders(@PathVariable Long userId) {
        return ApiResponse.success(orderApplicationService.listOrders(userId));
    }

    @GetMapping("/{orderId}")
    public ApiResponse<OrderDto> getOrder(@PathVariable Long userId, @PathVariable Long orderId) {
        return ApiResponse.success(orderApplicationService.getOrder(userId, orderId));
    }

    @PostMapping("/{orderId}/cancel")
    public ApiResponse<OrderDto> cancelOrder(@PathVariable Long userId, @PathVariable Long orderId) {
        return ApiResponse.success(orderApplicationService.cancelOrder(userId, orderId));
    }

    @PostMapping("/{orderId}/refund")
    public ApiResponse<OrderDto> refundOrder(@PathVariable Long userId, @PathVariable Long orderId) {
        return ApiResponse.success(orderApplicationService.refundOrder(userId, orderId));
    }
}
