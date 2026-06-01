package com.goodstrade.account.domain.model;

import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.common.exception.ErrorCode;
import com.goodstrade.common.money.MoneyUtils;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class MerchantAccount {

    private Long id;
    private Long merchantId;
    private BigDecimal balance;
    private int version;

    public static MerchantAccount create(Long merchantId) {
        return MerchantAccount.builder()
                .merchantId(merchantId)
                .balance(BigDecimal.ZERO)
                .version(0)
                .build();
    }

    public void credit(BigDecimal amount) {
        validatePositive(amount);
        this.balance = MoneyUtils.normalize(this.balance.add(amount));
    }

    public void debit(BigDecimal amount) {
        validatePositive(amount);
        if (this.balance.compareTo(amount) < 0) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_BALANCE, "商家账户余额不足");
        }
        this.balance = MoneyUtils.normalize(this.balance.subtract(amount));
    }

    private void validatePositive(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "金额必须大于0");
        }
    }
}
