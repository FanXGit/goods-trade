package com.goodstrade.order.infrastructure.client;

import com.goodstrade.common.api.ApiResponse;
import lombok.Data;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@FeignClient(name = "account-service", url = "${clients.account.url}")
public interface AccountClient {

    @PostMapping("/internal/users/{userId}/payments")
    ApiResponse<Void> pay(@PathVariable("userId") Long userId, @RequestBody PaymentRequest request);

    @PostMapping("/internal/users/{userId}/refunds")
    ApiResponse<Void> refund(@PathVariable("userId") Long userId, @RequestBody PaymentRequest request);

    @Data
    class PaymentRequest {
        private Long merchantId;
        private Long orderId;
        private BigDecimal amount;
    }
}
