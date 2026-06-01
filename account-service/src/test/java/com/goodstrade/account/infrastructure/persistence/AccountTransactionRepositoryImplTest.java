package com.goodstrade.account.infrastructure.persistence;

import com.goodstrade.account.domain.model.AccountTransaction;
import com.goodstrade.account.domain.model.TransactionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountTransactionRepositoryImplTest {

    @Mock
    private AccountTransactionMapper accountTransactionMapper;

    @InjectMocks
    private AccountTransactionRepositoryImpl repository;

    @Test
    void saveAndSum() {
        AccountTransaction tx = AccountTransaction.ofUser(1L, 2L, 3L, TransactionType.DEBIT, BigDecimal.ONE);
        assertThat(repository.save(tx)).isSameAs(tx);
        verify(accountTransactionMapper).insert(tx);

        LocalDateTime start = LocalDateTime.now().minusDays(1);
        LocalDateTime end = LocalDateTime.now().plusDays(1);
        when(accountTransactionMapper.sumUserDebitByMerchantAndDateRange(2L, start, end))
                .thenReturn(new BigDecimal("10"));
        assertThat(repository.sumUserDebitByMerchantAndDateRange(2L, start, end))
                .isEqualByComparingTo("10");

        when(accountTransactionMapper.findByMerchantIdAndDateRange(2L, start, end))
                .thenReturn(java.util.List.of(tx));
        assertThat(repository.findByMerchantIdAndDateRange(2L, start, end)).hasSize(1);
    }
}
