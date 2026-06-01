package com.goodstrade.settlement.infrastructure.client;

import com.goodstrade.common.api.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "merchant-service", url = "${clients.merchant.url}")
public interface MerchantClient {

    @GetMapping("/internal/merchants/ids")
    ApiResponse<List<Long>> listMerchantIds();
}
