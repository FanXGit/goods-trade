package com.goodstrade.account.domain.model;

import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.common.exception.ErrorCode;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MerchantAccountTest {

    @Test
    void creditIncreasesBalance() {
        MerchantAccount account = MerchantAccount.create(1L);
        account.credit(new BigDecimal("20.00"));
        assertThat(account.getBalance()).isEqualByComparingTo("20.00");
    }

    @Test
    void debitInsufficientBalance() {
        MerchantAccount account = MerchantAccount.create(1L);
        assertThatThrownBy(() -> account.debit(new BigDecimal("1.00")))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo(ErrorCode.INSUFFICIENT_BALANCE.getCode());
    }

    @Test
    void debitRejectsInvalidAmount() {
        MerchantAccount account = MerchantAccount.create(1L);
        assertThatThrownBy(() -> account.debit(null)).isInstanceOf(BusinessException.class);
    }

    @Test
    void debitSuccess() {
        MerchantAccount account = MerchantAccount.create(1L);
        account.credit(new BigDecimal("10.00"));
        account.debit(new BigDecimal("4.00"));
        assertThat(account.getBalance()).isEqualByComparingTo("6.00");
    }

    @Test
    void creditRejectsInvalidAmount() {
        MerchantAccount account = MerchantAccount.create(1L);
        assertThatThrownBy(() -> account.credit(BigDecimal.ZERO)).isInstanceOf(BusinessException.class);
    }

    @Test
    void builderAndGetters() {
        MerchantAccount account = MerchantAccount.builder().id(1L).merchantId(2L)
                .balance(new BigDecimal("3.00")).version(1).build();
        assertThat(account.getId()).isEqualTo(1L);
        assertThat(account.getMerchantId()).isEqualTo(2L);
        assertThat(account.getBalance()).isEqualByComparingTo("3.00");
        assertThat(account.getVersion()).isEqualTo(1);
        assertThat(account.toString()).isNotBlank();
    }
}
