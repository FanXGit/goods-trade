package com.goodstrade.account.application.service;

import com.goodstrade.account.application.command.DepositCommand;
import com.goodstrade.account.application.command.PaymentCommand;
import com.goodstrade.account.application.dto.AccountDto;
import com.goodstrade.account.domain.model.MerchantAccount;
import com.goodstrade.account.domain.model.UserAccount;
import com.goodstrade.account.domain.repository.AccountTransactionRepository;
import com.goodstrade.account.domain.repository.MerchantAccountRepository;
import com.goodstrade.account.domain.repository.UserAccountRepository;
import com.goodstrade.account.infrastructure.idempotency.IdempotencyService;
import com.goodstrade.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountApplicationServiceTest {

    @Mock
    private UserAccountRepository userAccountRepository;
    @Mock
    private MerchantAccountRepository merchantAccountRepository;
    @Mock
    private AccountTransactionRepository transactionRepository;
    @Mock
    private IdempotencyService idempotencyService;

    @InjectMocks
    private AccountApplicationService accountApplicationService;

    @Test
    void depositWithoutIdempotency() {
        DepositCommand command = new DepositCommand();
        command.setAmount(new BigDecimal("10"));
        when(userAccountRepository.findByUserId(1L)).thenReturn(Optional.of(UserAccount.create(1L)));
        when(userAccountRepository.updateBalance(any())).thenReturn(true);
        assertThat(accountApplicationService.deposit(1L, command, null).getBalance())
                .isEqualByComparingTo("10.00");
    }

    @Test
    void depositWithIdempotency() {
        DepositCommand command = new DepositCommand();
        command.setAmount(new BigDecimal("10"));
        AccountDto dto = AccountDto.builder().ownerId(1L).balance(new BigDecimal("10")).build();
        when(idempotencyService.execute(eq("idem"), eq(AccountDto.class), any()))
                .thenAnswer(inv -> ((Supplier<AccountDto>) inv.getArgument(2)).get());
        when(userAccountRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(userAccountRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(userAccountRepository.updateBalance(any())).thenReturn(true);
        assertThat(accountApplicationService.deposit(1L, command, "idem").getBalance())
                .isEqualByComparingTo("10.00");
    }

    @Test
    void depositUpdateFails() {
        DepositCommand command = new DepositCommand();
        command.setAmount(new BigDecimal("10"));
        when(userAccountRepository.findByUserId(1L)).thenReturn(Optional.of(UserAccount.create(1L)));
        when(userAccountRepository.updateBalance(any())).thenReturn(false);
        assertThatThrownBy(() -> accountApplicationService.deposit(1L, command, null))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void getAccountsCreateIfMissing() {
        when(userAccountRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(userAccountRepository.save(any())).thenReturn(UserAccount.create(1L));
        assertThat(accountApplicationService.getUserAccount(1L).getOwnerId()).isEqualTo(1L);

        when(merchantAccountRepository.findByMerchantId(2L)).thenReturn(Optional.empty());
        when(merchantAccountRepository.save(any())).thenReturn(MerchantAccount.create(2L));
        assertThat(accountApplicationService.getMerchantAccount(2L).getOwnerId()).isEqualTo(2L);
    }

    @Test
    void processPaymentSuccess() {
        PaymentCommand command = new PaymentCommand();
        command.setMerchantId(2L);
        command.setOrderId(3L);
        command.setAmount(new BigDecimal("5"));
        UserAccount user = UserAccount.create(1L);
        user.deposit(new BigDecimal("10"));
        MerchantAccount merchant = MerchantAccount.create(2L);
        when(userAccountRepository.findByUserId(1L)).thenReturn(Optional.of(user));
        when(merchantAccountRepository.findByMerchantId(2L)).thenReturn(Optional.of(merchant));
        when(userAccountRepository.updateBalance(any())).thenReturn(true);
        when(merchantAccountRepository.updateBalance(any())).thenReturn(true);
        accountApplicationService.processPayment(1L, command);
        verify(transactionRepository, times(2)).save(any());
    }

    @Test
    void processPaymentMerchantUpdateFails() {
        PaymentCommand command = new PaymentCommand();
        command.setMerchantId(2L);
        command.setOrderId(3L);
        command.setAmount(new BigDecimal("5"));
        UserAccount user = UserAccount.create(1L);
        user.deposit(new BigDecimal("10"));
        when(userAccountRepository.findByUserId(1L)).thenReturn(Optional.of(user));
        when(merchantAccountRepository.findByMerchantId(2L)).thenReturn(Optional.of(MerchantAccount.create(2L)));
        when(userAccountRepository.updateBalance(any())).thenReturn(true);
        when(merchantAccountRepository.updateBalance(any())).thenReturn(false);
        assertThatThrownBy(() -> accountApplicationService.processPayment(1L, command))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void processPaymentUserUpdateFails() {
        PaymentCommand command = new PaymentCommand();
        command.setMerchantId(2L);
        command.setOrderId(3L);
        command.setAmount(new BigDecimal("5"));
        UserAccount user = UserAccount.create(1L);
        user.deposit(new BigDecimal("10"));
        when(userAccountRepository.findByUserId(1L)).thenReturn(Optional.of(user));
        when(merchantAccountRepository.findByMerchantId(2L)).thenReturn(Optional.of(MerchantAccount.create(2L)));
        when(userAccountRepository.updateBalance(any())).thenReturn(false);
        assertThatThrownBy(() -> accountApplicationService.processPayment(1L, command))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void processRefundSuccess() {
        PaymentCommand command = new PaymentCommand();
        command.setMerchantId(2L);
        command.setOrderId(3L);
        command.setAmount(new BigDecimal("5"));
        MerchantAccount merchant = MerchantAccount.create(2L);
        merchant.credit(new BigDecimal("5"));
        when(userAccountRepository.findByUserId(1L)).thenReturn(Optional.of(UserAccount.create(1L)));
        when(merchantAccountRepository.findByMerchantId(2L)).thenReturn(Optional.of(merchant));
        when(merchantAccountRepository.updateBalance(any())).thenReturn(true);
        when(userAccountRepository.updateBalance(any())).thenReturn(true);
        accountApplicationService.processRefund(1L, command);
        verify(transactionRepository, times(2)).save(any());
    }

    @Test
    void processRefundUserUpdateFails() {
        PaymentCommand command = new PaymentCommand();
        command.setMerchantId(2L);
        command.setOrderId(3L);
        command.setAmount(new BigDecimal("5"));
        MerchantAccount merchant = MerchantAccount.create(2L);
        merchant.credit(new BigDecimal("5"));
        when(userAccountRepository.findByUserId(1L)).thenReturn(Optional.of(UserAccount.create(1L)));
        when(merchantAccountRepository.findByMerchantId(2L)).thenReturn(Optional.of(merchant));
        when(merchantAccountRepository.updateBalance(any())).thenReturn(true);
        when(userAccountRepository.updateBalance(any())).thenReturn(false);
        assertThatThrownBy(() -> accountApplicationService.processRefund(1L, command))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void processRefundMerchantUpdateFails() {
        PaymentCommand command = new PaymentCommand();
        command.setMerchantId(2L);
        command.setOrderId(3L);
        command.setAmount(new BigDecimal("5"));
        MerchantAccount merchant = MerchantAccount.create(2L);
        merchant.credit(new BigDecimal("5"));
        when(userAccountRepository.findByUserId(1L)).thenReturn(Optional.of(UserAccount.create(1L)));
        when(merchantAccountRepository.findByMerchantId(2L)).thenReturn(Optional.of(merchant));
        when(merchantAccountRepository.updateBalance(any())).thenReturn(false);
        assertThatThrownBy(() -> accountApplicationService.processRefund(1L, command))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void sumUserDebitForDateNullReturnsZero() {
        when(transactionRepository.sumUserDebitByMerchantAndDateRange(any(), any(), any())).thenReturn(null);
        assertThat(accountApplicationService.sumUserDebitForDate(1L, LocalDate.now(), ZoneId.of("Asia/Shanghai")))
                .isEqualByComparingTo("0");
    }

    @Test
    void sumUserDebitForDateReturnsSum() {
        when(transactionRepository.sumUserDebitByMerchantAndDateRange(any(), any(), any()))
                .thenReturn(new BigDecimal("12.50"));
        assertThat(accountApplicationService.sumUserDebitForDate(1L, LocalDate.now(), ZoneId.of("Asia/Shanghai")))
                .isEqualByComparingTo("12.50");
    }

    @Test
    void getAccountsWhenExisting() {
        when(userAccountRepository.findByUserId(1L)).thenReturn(Optional.of(UserAccount.create(1L)));
        when(merchantAccountRepository.findByMerchantId(2L)).thenReturn(Optional.of(MerchantAccount.create(2L)));
        assertThat(accountApplicationService.getUserAccount(1L).getOwnerId()).isEqualTo(1L);
        assertThat(accountApplicationService.getMerchantAccount(2L).getOwnerId()).isEqualTo(2L);
    }
}
