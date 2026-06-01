package com.goodstrade.account.interfaces.internal;

import com.goodstrade.account.application.command.PaymentCommand;
import com.goodstrade.account.application.service.AccountApplicationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InternalAccountControllerTest {

    @Mock
    private AccountApplicationService accountApplicationService;

    @InjectMocks
    private InternalAccountController controller;

    @Test
    void internalEndpoints() {
        doNothing().when(accountApplicationService).processPayment(eq(1L), any());
        PaymentCommand payment = new PaymentCommand();
        payment.setMerchantId(2L);
        payment.setOrderId(3L);
        payment.setAmount(new BigDecimal("1.00"));
        assertThat(controller.pay(1L, payment).getCode()).isZero();

        doNothing().when(accountApplicationService).processRefund(eq(1L), any());
        assertThat(controller.refund(1L, payment).getCode()).isZero();

        when(accountApplicationService.sumUserDebitForDate(eq(2L), any(), any()))
                .thenReturn(new BigDecimal("100"));
        assertThat(controller.sumDebit(2L, LocalDate.of(2024, 6, 1)).getData())
                .isEqualByComparingTo("100");
    }
}
