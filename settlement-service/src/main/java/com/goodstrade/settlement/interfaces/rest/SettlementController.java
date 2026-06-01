package com.goodstrade.settlement.interfaces.rest;

import com.goodstrade.common.api.ApiResponse;
import com.goodstrade.settlement.application.dto.SettlementDiscrepancyDto;
import com.goodstrade.settlement.application.dto.SettlementReportDto;
import com.goodstrade.settlement.application.service.SettlementApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/merchants/{merchantId}/settlements")
@RequiredArgsConstructor
public class SettlementController {

    private final SettlementApplicationService settlementApplicationService;

    @GetMapping
    public ApiResponse<?> listOrGet(@PathVariable Long merchantId,
                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date != null) {
            return ApiResponse.success(settlementApplicationService.getReport(merchantId, date));
        }
        return ApiResponse.success(settlementApplicationService.listReports(merchantId));
    }

    @PostMapping("/trigger")
    public ApiResponse<SettlementReportDto> trigger(@PathVariable Long merchantId,
                                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate settlementDate = date != null ? date : LocalDate.now(settlementApplicationService.getZoneId()).minusDays(1);
        return ApiResponse.success(settlementApplicationService.settleMerchant(merchantId, settlementDate));
    }

    @GetMapping("/discrepancies")
    public ApiResponse<List<SettlementDiscrepancyDto>> discrepancies(@PathVariable Long merchantId) {
        return ApiResponse.success(settlementApplicationService.listDiscrepancies(merchantId));
    }
}
