package com.goodstrade.settlement.infrastructure.persistence;

import com.goodstrade.common.api.ApiResponse;
import com.goodstrade.settlement.application.service.SettlementApplicationService;
import com.goodstrade.settlement.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class SettlementRepositoryIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private SettlementApplicationService settlementApplicationService;

    @Test
    void settleMerchantPersistsReportAndDiscrepancy() {
        LocalDate date = LocalDate.of(2025, 6, 1);
        when(orderClient.sumSold(7L, date)).thenReturn(ApiResponse.success(new BigDecimal("50.00")));
        when(accountClient.sumDebit(7L, date)).thenReturn(ApiResponse.success(new BigDecimal("40.00")));

        var report = settlementApplicationService.settleMerchant(7L, date);
        assertThat(report.isMatched()).isFalse();
        assertThat(settlementApplicationService.listDiscrepancies(7L)).hasSize(1);

        var cached = settlementApplicationService.settleMerchant(7L, date);
        assertThat(cached.getId()).isEqualTo(report.getId());
    }
}
