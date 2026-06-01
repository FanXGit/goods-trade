package com.goodstrade.settlement.application.service;

import com.goodstrade.common.api.ApiResponse;
import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.settlement.domain.model.SettlementReport;
import com.goodstrade.settlement.domain.repository.MerchantIdProvider;
import com.goodstrade.settlement.domain.repository.SettlementDiscrepancyRepository;
import com.goodstrade.settlement.domain.repository.SettlementReportRepository;
import com.goodstrade.settlement.infrastructure.client.AccountClient;
import com.goodstrade.settlement.infrastructure.client.OrderClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SettlementApplicationServiceTest {

    @Mock
    private SettlementReportRepository reportRepository;
    @Mock
    private SettlementDiscrepancyRepository discrepancyRepository;
    @Mock
    private MerchantIdProvider merchantIdProvider;
    @Mock
    private OrderClient orderClient;
    @Mock
    private AccountClient accountClient;

    @InjectMocks
    private SettlementApplicationService settlementApplicationService;

    @Test
    void settleMerchantReturnsExisting() {
        LocalDate date = LocalDate.of(2024, 1, 1);
        SettlementReport existing = SettlementReport.create(1L, date, BigDecimal.TEN, BigDecimal.TEN);
        when(reportRepository.findByMerchantIdAndDate(1L, date)).thenReturn(Optional.of(existing));
        assertThat(settlementApplicationService.settleMerchant(1L, date).isMatched()).isTrue();
    }

    @Test
    void settleMerchantCreatesDiscrepancyOnMismatch() {
        LocalDate date = LocalDate.of(2024, 1, 2);
        when(reportRepository.findByMerchantIdAndDate(1L, date)).thenReturn(Optional.empty());
        when(orderClient.sumSold(1L, date)).thenReturn(ApiResponse.success(new BigDecimal("100")));
        when(accountClient.sumDebit(1L, date)).thenReturn(ApiResponse.success(new BigDecimal("80")));
        when(reportRepository.save(any())).thenAnswer(inv -> {
            SettlementReport r = inv.getArgument(0);
            return SettlementReport.builder()
                    .id(5L)
                    .merchantId(r.getMerchantId())
                    .settlementDate(r.getSettlementDate())
                    .soldAmount(r.getSoldAmount())
                    .userDebitAmount(r.getUserDebitAmount())
                    .matched(r.isMatched())
                    .createdAt(r.getCreatedAt())
                    .build();
        });
        var dto = settlementApplicationService.settleMerchant(1L, date);
        assertThat(dto.isMatched()).isFalse();
        verify(discrepancyRepository).save(any());
    }

    @Test
    void settleMerchantNullResponsesUseZero() {
        LocalDate date = LocalDate.of(2024, 1, 3);
        when(reportRepository.findByMerchantIdAndDate(1L, date)).thenReturn(Optional.empty());
        when(orderClient.sumSold(1L, date)).thenReturn(null);
        when(accountClient.sumDebit(1L, date)).thenReturn(ApiResponse.success(null));
        when(reportRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        assertThat(settlementApplicationService.settleMerchant(1L, date).isMatched()).isTrue();
    }

    @Test
    void settleAllMerchants() {
        when(merchantIdProvider.findAllMerchantIds()).thenReturn(List.of(1L, 2L));
        when(reportRepository.findByMerchantIdAndDate(any(), any())).thenReturn(Optional.of(
                SettlementReport.create(1L, LocalDate.now(), BigDecimal.ZERO, BigDecimal.ZERO)));
        settlementApplicationService.settleAllMerchants(LocalDate.now());
    }

    @Test
    void listAndGetReports() {
        when(reportRepository.findByMerchantId(1L))
                .thenReturn(List.of(SettlementReport.create(1L, LocalDate.now(), BigDecimal.ONE, BigDecimal.ONE)));
        assertThat(settlementApplicationService.listReports(1L)).hasSize(1);

        when(reportRepository.findByMerchantIdAndDate(1L, LocalDate.now())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> settlementApplicationService.getReport(1L, LocalDate.now()))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void listDiscrepancies() {
        when(discrepancyRepository.findByMerchantId(1L)).thenReturn(List.of());
        assertThat(settlementApplicationService.listDiscrepancies(1L)).isEmpty();
    }

    @Test
    void getZoneId() {
        ReflectionTestUtils.setField(settlementApplicationService, "zoneId", "UTC");
        assertThat(settlementApplicationService.getZoneId().getId()).isEqualTo("UTC");
    }
}
