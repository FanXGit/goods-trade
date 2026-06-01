package com.goodstrade.settlement.domain.repository;

import com.goodstrade.settlement.domain.model.SettlementDiscrepancy;
import com.goodstrade.settlement.domain.model.SettlementReport;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SettlementReportRepository {

    SettlementReport save(SettlementReport report);

    Optional<SettlementReport> findByMerchantIdAndDate(Long merchantId, LocalDate date);

    List<SettlementReport> findByMerchantId(Long merchantId);
}
