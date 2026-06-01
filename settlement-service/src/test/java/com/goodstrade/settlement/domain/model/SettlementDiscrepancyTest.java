package com.goodstrade.settlement.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class SettlementDiscrepancyTest {

    @Test
    void fromReportCalculatesDiff() {
        SettlementReport report = SettlementReport.builder()
                .id(10L)
                .merchantId(1L)
                .settlementDate(LocalDate.now())
                .soldAmount(new BigDecimal("100.00"))
                .userDebitAmount(new BigDecimal("80.00"))
                .matched(false)
                .build();
        SettlementDiscrepancy discrepancy = SettlementDiscrepancy.fromReport(report, "mismatch");
        assertThat(discrepancy.getDiffAmount()).isEqualByComparingTo("20.00");
        assertThat(discrepancy.getReportId()).isEqualTo(10L);
        assertThat(discrepancy.getReason()).isEqualTo("mismatch");
    }
}
