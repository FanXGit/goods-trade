package com.goodstrade.account.application.command;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class AccountCommandsTest {

    @Test
    void depositCommandAccessors() {
        DepositCommand command = new DepositCommand();
        command.setAmount(new BigDecimal("15.00"));
        assertThat(command.getAmount()).isEqualByComparingTo("15.00");
        assertThat(command.toString()).contains("amount");
    }

    @Test
    void paymentCommandAccessors() {
        PaymentCommand command = new PaymentCommand();
        command.setMerchantId(2L);
        command.setOrderId(3L);
        command.setAmount(new BigDecimal("5.00"));
        assertThat(command.getMerchantId()).isEqualTo(2L);
        assertThat(command.getOrderId()).isEqualTo(3L);
        assertThat(command.getAmount()).isEqualByComparingTo("5.00");
        assertThat(command.toString()).contains("amount");
    }
}
