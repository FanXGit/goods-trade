package com.goodstrade.settlement.domain.model;

import com.goodstrade.common.money.MoneyUtils;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class SettlementDiscrepancy {

    private Long id;
    private Long reportId;
    private Long merchantId;
    private BigDecimal soldAmount;
    private BigDecimal userDebitAmount;
    private BigDecimal diffAmount;
    private String reason;
    private LocalDateTime createdAt;

    public static SettlementDiscrepancy fromReport(SettlementReport report, String reason) {
        BigDecimal diff = MoneyUtils.normalize(report.getSoldAmount().subtract(report.getUserDebitAmount()));
        return SettlementDiscrepancy.builder()
                .reportId(report.getId())
                .merchantId(report.getMerchantId())
                .soldAmount(report.getSoldAmount())
                .userDebitAmount(report.getUserDebitAmount())
                .diffAmount(diff)
                .reason(reason)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
