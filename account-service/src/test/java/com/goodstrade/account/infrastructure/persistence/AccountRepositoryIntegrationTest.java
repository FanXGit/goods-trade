package com.goodstrade.account.infrastructure.persistence;

import com.goodstrade.account.application.command.DepositCommand;
import com.goodstrade.account.application.command.PaymentCommand;
import com.goodstrade.account.application.service.AccountApplicationService;
import com.goodstrade.account.support.AbstractIntegrationTest;
import com.goodstrade.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountRepositoryIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private AccountApplicationService accountApplicationService;

    @Test
    void depositAndPay() {
        DepositCommand deposit = new DepositCommand();
        deposit.setAmount(new BigDecimal("100.00"));
        accountApplicationService.deposit(10L, deposit, null);

        PaymentCommand payment = new PaymentCommand();
        payment.setMerchantId(20L);
        payment.setOrderId(1L);
        payment.setAmount(new BigDecimal("30.00"));
        accountApplicationService.processPayment(10L, payment);

        assertThat(accountApplicationService.getUserAccount(10L).getBalance())
                .isEqualByComparingTo("70.00");
        assertThat(accountApplicationService.getMerchantAccount(20L).getBalance())
                .isEqualByComparingTo("30.00");
    }

    @Test
    void payWithInsufficientBalance() {
        PaymentCommand payment = new PaymentCommand();
        payment.setMerchantId(20L);
        payment.setOrderId(2L);
        payment.setAmount(new BigDecimal("1.00"));
        assertThatThrownBy(() -> accountApplicationService.processPayment(11L, payment))
                .isInstanceOf(BusinessException.class);
    }
}
