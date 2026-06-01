package com.goodstrade.settlement.infrastructure.persistence;

import com.goodstrade.settlement.domain.model.SettlementReport;
import com.goodstrade.settlement.domain.repository.SettlementReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SettlementReportRepositoryImpl implements SettlementReportRepository {

    private final SettlementReportMapper settlementReportMapper;

    @Override
    public SettlementReport save(SettlementReport report) {
        settlementReportMapper.insert(report);
        return report;
    }

    @Override
    public Optional<SettlementReport> findByMerchantIdAndDate(Long merchantId, LocalDate date) {
        return Optional.ofNullable(settlementReportMapper.findByMerchantIdAndDate(merchantId, date));
    }

    @Override
    public List<SettlementReport> findByMerchantId(Long merchantId) {
        return settlementReportMapper.findByMerchantId(merchantId);
    }
}
