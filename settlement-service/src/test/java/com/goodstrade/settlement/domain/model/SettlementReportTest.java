package com.goodstrade.settlement.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class SettlementReportTest {

    @Test
    void createMatchedWhenEqual() {
        SettlementReport report = SettlementReport.create(1L, LocalDate.of(2024, 1, 1),
                new BigDecimal("100.00"), new BigDecimal("100.00"));
        assertThat(report.isMatched()).isTrue();
    }

    @Test
    void createMismatchWhenDifferent() {
        SettlementReport report = SettlementReport.create(1L, LocalDate.of(2024, 1, 1),
                new BigDecimal("100.00"), new BigDecimal("90.00"));
        assertThat(report.isMatched()).isFalse();
    }
}
