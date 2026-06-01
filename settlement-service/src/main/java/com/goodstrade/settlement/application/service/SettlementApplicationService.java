package com.goodstrade.settlement.application.service;

import com.goodstrade.common.api.ApiResponse;
import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.common.exception.ErrorCode;
import com.goodstrade.settlement.application.dto.SettlementDiscrepancyDto;
import com.goodstrade.settlement.application.dto.SettlementReportDto;
import com.goodstrade.settlement.domain.model.SettlementDiscrepancy;
import com.goodstrade.settlement.domain.model.SettlementReport;
import com.goodstrade.settlement.domain.repository.MerchantIdProvider;
import com.goodstrade.settlement.domain.repository.SettlementDiscrepancyRepository;
import com.goodstrade.settlement.domain.repository.SettlementReportRepository;
import com.goodstrade.settlement.infrastructure.client.AccountClient;
import com.goodstrade.settlement.infrastructure.client.OrderClient;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SettlementApplicationService {

    private final SettlementReportRepository reportRepository;
    private final SettlementDiscrepancyRepository discrepancyRepository;
    private final MerchantIdProvider merchantIdProvider;
    private final OrderClient orderClient;
    private final AccountClient accountClient;

    @Value("${app.settlement.zone:Asia/Shanghai}")
    private String zoneId;

    @Transactional
    public SettlementReportDto settleMerchant(Long merchantId, LocalDate date) {
        if (reportRepository.findByMerchantIdAndDate(merchantId, date).isPresent()) {
            return reportRepository.findByMerchantIdAndDate(merchantId, date)
                    .map(SettlementReportDto::from)
                    .orElseThrow();
        }

        BigDecimal soldAmount = extractBigDecimal(orderClient.sumSold(merchantId, date));
        BigDecimal userDebitAmount = extractBigDecimal(accountClient.sumDebit(merchantId, date));

        SettlementReport report = SettlementReport.create(merchantId, date, soldAmount, userDebitAmount);
        reportRepository.save(report);

        if (!report.isMatched()) {
            SettlementDiscrepancy discrepancy = SettlementDiscrepancy.fromReport(report,
                    "当日已售金额与用户账户扣款金额不一致");
            discrepancyRepository.save(discrepancy);
        }

        return SettlementReportDto.from(report);
    }

    @Transactional
    public void settleAllMerchants(LocalDate date) {
        for (Long merchantId : merchantIdProvider.findAllMerchantIds()) {
            settleMerchant(merchantId, date);
        }
    }

    @Transactional(readOnly = true)
    public List<SettlementReportDto> listReports(Long merchantId) {
        return reportRepository.findByMerchantId(merchantId).stream()
                .map(SettlementReportDto::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SettlementReportDto getReport(Long merchantId, LocalDate date) {
        return reportRepository.findByMerchantIdAndDate(merchantId, date)
                .map(SettlementReportDto::from)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "结算报告不存在"));
    }

    @Transactional(readOnly = true)
    public List<SettlementDiscrepancyDto> listDiscrepancies(Long merchantId) {
        return discrepancyRepository.findByMerchantId(merchantId).stream()
                .map(SettlementDiscrepancyDto::from)
                .collect(Collectors.toList());
    }

    public ZoneId getZoneId() {
        return ZoneId.of(zoneId);
    }

    private BigDecimal extractBigDecimal(ApiResponse<BigDecimal> response) {
        if (response == null || response.getData() == null) {
            return BigDecimal.ZERO;
        }
        return response.getData();
    }
}
