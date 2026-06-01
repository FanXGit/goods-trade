package com.goodstrade.settlement.application.dto;

import com.goodstrade.settlement.domain.model.SettlementDiscrepancy;
import com.goodstrade.settlement.domain.model.SettlementReport;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class SettlementDtosTest {

    @Test
    void reportAndDiscrepancyDtos() {
        SettlementReport report = SettlementReport.builder()
                .id(1L)
                .merchantId(2L)
                .settlementDate(LocalDate.of(2024, 1, 1))
                .soldAmount(BigDecimal.TEN)
                .userDebitAmount(BigDecimal.TEN)
                .matched(true)
                .createdAt(LocalDateTime.now())
                .build();
        assertThat(SettlementReportDto.from(report).isMatched()).isTrue();

        SettlementDiscrepancy discrepancy = SettlementDiscrepancy.builder()
                .id(3L)
                .reportId(1L)
                .merchantId(2L)
                .soldAmount(BigDecimal.TEN)
                .userDebitAmount(BigDecimal.ONE)
                .diffAmount(new BigDecimal("9.00"))
                .reason("r")
                .createdAt(LocalDateTime.now())
                .build();
        assertThat(SettlementDiscrepancyDto.from(discrepancy).getDiffAmount())
                .isEqualByComparingTo("9.00");
    }
}
