package com.goodstrade.account.interfaces.internal;

import com.goodstrade.common.api.ApiResponse;
import com.goodstrade.account.application.command.PaymentCommand;
import com.goodstrade.account.application.service.AccountApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/internal")
@RequiredArgsConstructor
public class InternalAccountController {

    private final AccountApplicationService accountApplicationService;

    @PostMapping("/users/{userId}/payments")
    public ApiResponse<Void> pay(@PathVariable Long userId, @Valid @RequestBody PaymentCommand command) {
        accountApplicationService.processPayment(userId, command);
        return ApiResponse.success();
    }

    @PostMapping("/users/{userId}/refunds")
    public ApiResponse<Void> refund(@PathVariable Long userId, @Valid @RequestBody PaymentCommand command) {
        accountApplicationService.processRefund(userId, command);
        return ApiResponse.success();
    }

    @GetMapping("/merchants/{merchantId}/debit-sum")
    public ApiResponse<BigDecimal> sumDebit(@PathVariable Long merchantId,
                                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ApiResponse.success(accountApplicationService.sumUserDebitForDate(merchantId, date,
                java.time.ZoneId.of("Asia/Shanghai")));
    }
}
