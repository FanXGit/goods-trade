package com.goodstrade.settlement.domain.model;

import com.goodstrade.common.money.MoneyUtils;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
public class SettlementReport {

    private Long id;
    private Long merchantId;
    private LocalDate settlementDate;
    private BigDecimal soldAmount;
    private BigDecimal userDebitAmount;
    private boolean matched;
    private LocalDateTime createdAt;

    public static SettlementReport create(Long merchantId, LocalDate settlementDate,
                                            BigDecimal soldAmount, BigDecimal userDebitAmount) {
        BigDecimal sold = MoneyUtils.normalize(soldAmount);
        BigDecimal debit = MoneyUtils.normalize(userDebitAmount);
        return SettlementReport.builder()
                .merchantId(merchantId)
                .settlementDate(settlementDate)
                .soldAmount(sold)
                .userDebitAmount(debit)
                .matched(sold.compareTo(debit) == 0)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
