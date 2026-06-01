package com.goodstrade.order.interfaces.internal;

import com.goodstrade.common.api.ApiResponse;
import com.goodstrade.order.application.service.OrderApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;

@RestController
@RequestMapping("/internal/merchants/{merchantId}")
@RequiredArgsConstructor
public class InternalOrderController {

    private final OrderApplicationService orderApplicationService;

    @GetMapping("/sold-sum")
    public ApiResponse<BigDecimal> sumSold(@PathVariable Long merchantId,
                                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ApiResponse.success(orderApplicationService.sumPaidAmountForDate(merchantId, date,
                ZoneId.of("Asia/Shanghai")));
    }
}
