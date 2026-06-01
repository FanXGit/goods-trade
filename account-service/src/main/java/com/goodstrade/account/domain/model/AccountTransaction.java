package com.goodstrade.account.domain.model;

import com.goodstrade.common.money.MoneyUtils;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class AccountTransaction {

    private Long id;
    private String accountType;
    private Long accountOwnerId;
    private Long merchantId;
    private Long orderId;
    private TransactionType type;
    private BigDecimal amount;
    private LocalDateTime createdAt;

    public static AccountTransaction ofUser(Long userId, Long merchantId, Long orderId,
                                            TransactionType type, BigDecimal amount) {
        return AccountTransaction.builder()
                .accountType("USER")
                .accountOwnerId(userId)
                .merchantId(merchantId)
                .orderId(orderId)
                .type(type)
                .amount(MoneyUtils.normalize(amount))
                .createdAt(LocalDateTime.now())
                .build();
    }

    public static AccountTransaction ofMerchant(Long merchantId, Long orderId,
                                              TransactionType type, BigDecimal amount) {
        return AccountTransaction.builder()
                .accountType("MERCHANT")
                .accountOwnerId(merchantId)
                .merchantId(merchantId)
                .orderId(orderId)
                .type(type)
                .amount(MoneyUtils.normalize(amount))
                .createdAt(LocalDateTime.now())
                .build();
    }
}
