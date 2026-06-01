package com.goodstrade.merchant.interfaces.internal;

import com.goodstrade.common.api.ApiResponse;
import com.goodstrade.merchant.infrastructure.persistence.MerchantMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/internal/merchants")
@RequiredArgsConstructor
public class InternalMerchantController {

    private final MerchantMapper merchantMapper;

    @GetMapping("/ids")
    public ApiResponse<List<Long>> listIds() {
        return ApiResponse.success(merchantMapper.findAllIds());
    }
}
