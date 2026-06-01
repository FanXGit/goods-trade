package com.goodstrade.settlement.interfaces.rest;

import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.common.exception.ErrorCode;
import com.goodstrade.settlement.application.dto.SettlementDiscrepancyDto;
import com.goodstrade.settlement.application.dto.SettlementReportDto;
import com.goodstrade.settlement.application.service.SettlementApplicationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SettlementControllerTest {

    @Mock
    private SettlementApplicationService settlementApplicationService;

    @InjectMocks
    private SettlementController settlementController;

    @Test
    void settlementEndpoints() {
        SettlementReportDto report = SettlementReportDto.builder()
                .id(1L).merchantId(1L).settlementDate(LocalDate.now())
                .soldAmount(BigDecimal.TEN).userDebitAmount(BigDecimal.TEN).matched(true)
                .createdAt(LocalDateTime.now()).build();

        when(settlementApplicationService.listReports(1L)).thenReturn(List.of(report));
        assertThat(settlementController.listOrGet(1L, null).getData()).isInstanceOf(List.class);

        when(settlementApplicationService.getReport(1L, LocalDate.of(2024, 1, 1))).thenReturn(report);
        assertThat(settlementController.listOrGet(1L, LocalDate.of(2024, 1, 1)).getData())
                .isEqualTo(report);

        when(settlementApplicationService.getZoneId()).thenReturn(ZoneId.of("Asia/Shanghai"));
        when(settlementApplicationService.settleMerchant(eq(1L), any())).thenReturn(report);
        assertThat(settlementController.trigger(1L, null).getData()).isEqualTo(report);
        assertThat(settlementController.trigger(1L, LocalDate.of(2024, 1, 1)).getData()).isEqualTo(report);

        when(settlementApplicationService.listDiscrepancies(1L))
                .thenReturn(List.of(SettlementDiscrepancyDto.builder()
                        .id(1L).merchantId(1L).diffAmount(BigDecimal.ONE).reason("r").build()));
        assertThat(settlementController.discrepancies(1L).getData()).hasSize(1);

        when(settlementApplicationService.getReport(1L, LocalDate.of(2099, 1, 1)))
                .thenThrow(new BusinessException(ErrorCode.NOT_FOUND));
        assertThatThrownBy(() -> settlementController.listOrGet(1L, LocalDate.of(2099, 1, 1)))
                .isInstanceOf(BusinessException.class);
    }
}
