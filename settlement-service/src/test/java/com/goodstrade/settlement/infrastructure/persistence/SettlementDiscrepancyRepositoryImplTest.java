package com.goodstrade.settlement.infrastructure.persistence;

import com.goodstrade.settlement.domain.model.SettlementDiscrepancy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SettlementDiscrepancyRepositoryImplTest {

    @Mock
    private SettlementDiscrepancyMapper settlementDiscrepancyMapper;

    @InjectMocks
    private SettlementDiscrepancyRepositoryImpl repository;

    @Test
    void operations() {
        SettlementDiscrepancy discrepancy = SettlementDiscrepancy.builder()
                .merchantId(1L).diffAmount(BigDecimal.ONE).reason("r").build();
        assertThat(repository.save(discrepancy)).isSameAs(discrepancy);
        verify(settlementDiscrepancyMapper).insert(discrepancy);

        when(settlementDiscrepancyMapper.findByMerchantId(1L)).thenReturn(List.of(discrepancy));
        assertThat(repository.findByMerchantId(1L)).hasSize(1);
    }
}
