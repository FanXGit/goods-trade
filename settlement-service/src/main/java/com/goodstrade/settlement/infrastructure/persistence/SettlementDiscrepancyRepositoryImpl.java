package com.goodstrade.settlement.infrastructure.persistence;

import com.goodstrade.settlement.domain.model.SettlementDiscrepancy;
import com.goodstrade.settlement.domain.repository.SettlementDiscrepancyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class SettlementDiscrepancyRepositoryImpl implements SettlementDiscrepancyRepository {

    private final SettlementDiscrepancyMapper settlementDiscrepancyMapper;

    @Override
    public SettlementDiscrepancy save(SettlementDiscrepancy discrepancy) {
        settlementDiscrepancyMapper.insert(discrepancy);
        return discrepancy;
    }

    @Override
    public List<SettlementDiscrepancy> findByMerchantId(Long merchantId) {
        return settlementDiscrepancyMapper.findByMerchantId(merchantId);
    }
}
