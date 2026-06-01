package com.goodstrade.account.domain.model;

import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.common.exception.ErrorCode;
import com.goodstrade.common.money.MoneyUtils;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class UserAccount {

    private Long id;
    private Long userId;
    private BigDecimal balance;
    private int version;

    public static UserAccount create(Long userId) {
        return UserAccount.builder()
                .userId(userId)
                .balance(BigDecimal.ZERO)
                .version(0)
                .build();
    }

    public void deposit(BigDecimal amount) {
        validatePositive(amount);
        this.balance = MoneyUtils.normalize(this.balance.add(amount));
    }

    public void debit(BigDecimal amount) {
        validatePositive(amount);
        if (this.balance.compareTo(amount) < 0) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_BALANCE);
        }
        this.balance = MoneyUtils.normalize(this.balance.subtract(amount));
    }

    public void credit(BigDecimal amount) {
        validatePositive(amount);
        this.balance = MoneyUtils.normalize(this.balance.add(amount));
    }

    private void validatePositive(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "金额必须大于0");
        }
    }
}
