package com.goodstrade.settlement.infrastructure.persistence;

import com.goodstrade.settlement.domain.model.SettlementReport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SettlementReportRepositoryImplTest {

    @Mock
    private SettlementReportMapper settlementReportMapper;

    @InjectMocks
    private SettlementReportRepositoryImpl repository;

    @Test
    void operations() {
        SettlementReport report = SettlementReport.create(1L, LocalDate.now(), BigDecimal.ONE, BigDecimal.ONE);
        assertThat(repository.save(report)).isSameAs(report);
        verify(settlementReportMapper).insert(report);

        when(settlementReportMapper.findByMerchantIdAndDate(1L, report.getSettlementDate())).thenReturn(report);
        assertThat(repository.findByMerchantIdAndDate(1L, report.getSettlementDate())).contains(report);

        when(settlementReportMapper.findByMerchantId(1L)).thenReturn(List.of(report));
        assertThat(repository.findByMerchantId(1L)).hasSize(1);
    }
}
