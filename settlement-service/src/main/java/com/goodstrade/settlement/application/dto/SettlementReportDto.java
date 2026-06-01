package com.goodstrade.settlement.application.dto;

import com.goodstrade.settlement.domain.model.SettlementReport;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
public class SettlementReportDto {

    private final Long id;
    private final Long merchantId;
    private final LocalDate settlementDate;
    private final BigDecimal soldAmount;
    private final BigDecimal userDebitAmount;
    private final boolean matched;
    private final LocalDateTime createdAt;

    public static SettlementReportDto from(SettlementReport report) {
        return SettlementReportDto.builder()
                .id(report.getId())
                .merchantId(report.getMerchantId())
                .settlementDate(report.getSettlementDate())
                .soldAmount(report.getSoldAmount())
                .userDebitAmount(report.getUserDebitAmount())
                .matched(report.isMatched())
                .createdAt(report.getCreatedAt())
                .build();
    }
}
