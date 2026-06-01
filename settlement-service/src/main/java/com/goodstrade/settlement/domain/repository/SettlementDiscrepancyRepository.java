package com.goodstrade.settlement.domain.repository;

import com.goodstrade.settlement.domain.model.SettlementDiscrepancy;

import java.util.List;

public interface SettlementDiscrepancyRepository {

    SettlementDiscrepancy save(SettlementDiscrepancy discrepancy);

    List<SettlementDiscrepancy> findByMerchantId(Long merchantId);
}
