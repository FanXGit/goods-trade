package com.goodstrade.merchant.interfaces.rest;

import com.goodstrade.common.api.ApiResponse;
import com.goodstrade.merchant.application.command.CreateMerchantCommand;
import com.goodstrade.merchant.application.dto.MerchantDto;
import com.goodstrade.merchant.application.service.MerchantApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/merchants")
@RequiredArgsConstructor
public class MerchantController {

    private final MerchantApplicationService merchantApplicationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MerchantDto> create(@Valid @RequestBody CreateMerchantCommand command) {
        return ApiResponse.success(merchantApplicationService.createMerchant(command));
    }

    @GetMapping("/{merchantId}")
    public ApiResponse<MerchantDto> get(@PathVariable Long merchantId) {
        return ApiResponse.success(merchantApplicationService.getMerchant(merchantId));
    }
}
