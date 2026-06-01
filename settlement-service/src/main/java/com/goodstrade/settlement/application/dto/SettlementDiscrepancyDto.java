package com.goodstrade.settlement.application.dto;

import com.goodstrade.settlement.domain.model.SettlementDiscrepancy;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class SettlementDiscrepancyDto {

    private final Long id;
    private final Long reportId;
    private final Long merchantId;
    private final BigDecimal soldAmount;
    private final BigDecimal userDebitAmount;
    private final BigDecimal diffAmount;
    private final String reason;
    private final LocalDateTime createdAt;

    public static SettlementDiscrepancyDto from(SettlementDiscrepancy discrepancy) {
        return SettlementDiscrepancyDto.builder()
                .id(discrepancy.getId())
                .reportId(discrepancy.getReportId())
                .merchantId(discrepancy.getMerchantId())
                .soldAmount(discrepancy.getSoldAmount())
                .userDebitAmount(discrepancy.getUserDebitAmount())
                .diffAmount(discrepancy.getDiffAmount())
                .reason(discrepancy.getReason())
                .createdAt(discrepancy.getCreatedAt())
                .build();
    }
}
