package com.goodstrade.account.domain.model;

import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.common.exception.ErrorCode;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserAccountTest {

    @Test
    void createStartsWithZeroBalance() {
        UserAccount account = UserAccount.create(1L);
        assertThat(account.getBalance()).isEqualByComparingTo("0.00");
    }

    @Test
    void depositAndCredit() {
        UserAccount account = UserAccount.create(1L);
        account.deposit(new BigDecimal("10.00"));
        account.credit(new BigDecimal("5.00"));
        assertThat(account.getBalance()).isEqualByComparingTo("15.00");
    }

    @Test
    void debitInsufficientBalance() {
        UserAccount account = UserAccount.create(1L);
        assertThatThrownBy(() -> account.debit(new BigDecimal("1.00")))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo(ErrorCode.INSUFFICIENT_BALANCE.getCode());
    }

    @Test
    void debitRejectsInvalidAmount() {
        UserAccount account = UserAccount.create(1L);
        account.deposit(BigDecimal.ONE);
        assertThatThrownBy(() -> account.debit(BigDecimal.ZERO))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> account.debit(null))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void builderAndGetters() {
        UserAccount account = UserAccount.builder().id(1L).userId(2L).balance(new BigDecimal("3.00")).version(1).build();
        assertThat(account.getId()).isEqualTo(1L);
        assertThat(account.getVersion()).isEqualTo(1);
    }
}
