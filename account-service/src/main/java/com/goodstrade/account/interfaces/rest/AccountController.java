package com.goodstrade.account.interfaces.rest;

import com.goodstrade.common.api.ApiResponse;
import com.goodstrade.account.application.command.DepositCommand;
import com.goodstrade.account.application.dto.AccountDto;
import com.goodstrade.account.application.service.AccountApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class AccountController {

    private final AccountApplicationService accountApplicationService;

    @GetMapping("/api/v1/users/{userId}/account")
    public ApiResponse<AccountDto> getUserAccount(@PathVariable Long userId) {
        return ApiResponse.success(accountApplicationService.getUserAccount(userId));
    }

    @PostMapping("/api/v1/users/{userId}/account/deposits")
    public ApiResponse<AccountDto> deposit(@PathVariable Long userId,
                                           @Valid @RequestBody DepositCommand command,
                                           @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        return ApiResponse.success(accountApplicationService.deposit(userId, command, idempotencyKey));
    }

    @GetMapping("/api/v1/merchants/{merchantId}/account")
    public ApiResponse<AccountDto> getMerchantAccount(@PathVariable Long merchantId) {
        return ApiResponse.success(accountApplicationService.getMerchantAccount(merchantId));
    }
}
