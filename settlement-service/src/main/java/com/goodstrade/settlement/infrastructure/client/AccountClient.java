package com.goodstrade.settlement.infrastructure.client;

import com.goodstrade.common.api.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;

@FeignClient(name = "account-service", url = "${clients.account.url}")
public interface AccountClient {

    @GetMapping("/internal/merchants/{merchantId}/debit-sum")
    ApiResponse<BigDecimal> sumDebit(@PathVariable("merchantId") Long merchantId,
                                     @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date);
}
