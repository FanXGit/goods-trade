package com.goodstrade.account.interfaces.rest;

import com.goodstrade.account.application.command.DepositCommand;
import com.goodstrade.account.application.dto.AccountDto;
import com.goodstrade.account.application.service.AccountApplicationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountControllerTest {

    @Mock
    private AccountApplicationService accountApplicationService;

    @InjectMocks
    private AccountController accountController;

    @Test
    void accountEndpoints() {
        when(accountApplicationService.getUserAccount(1L))
                .thenReturn(AccountDto.builder().ownerId(1L).balance(new BigDecimal("5")).build());
        assertThat(accountController.getUserAccount(1L).getData().getBalance())
                .isEqualByComparingTo("5");

        when(accountApplicationService.deposit(eq(1L), any(), eq("idem")))
                .thenReturn(AccountDto.builder().ownerId(1L).balance(new BigDecimal("10")).build());
        DepositCommand deposit = new DepositCommand();
        deposit.setAmount(new BigDecimal("10"));
        assertThat(accountController.deposit(1L, deposit, "idem").getData().getBalance())
                .isEqualByComparingTo("10");

        when(accountApplicationService.getMerchantAccount(2L))
                .thenReturn(AccountDto.builder().ownerId(2L).balance(BigDecimal.ZERO).build());
        assertThat(accountController.getMerchantAccount(2L).getData().getOwnerId()).isEqualTo(2L);
    }
}
