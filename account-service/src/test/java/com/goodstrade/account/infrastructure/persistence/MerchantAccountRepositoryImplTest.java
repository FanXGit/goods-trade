package com.goodstrade.account.infrastructure.persistence;

import com.goodstrade.account.domain.model.MerchantAccount;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MerchantAccountRepositoryImplTest {

    @Mock
    private MerchantAccountMapper merchantAccountMapper;

    @InjectMocks
    private MerchantAccountRepositoryImpl repository;

    @Test
    void operations() {
        MerchantAccount account = MerchantAccount.create(2L);
        assertThat(repository.save(account)).isSameAs(account);
        verify(merchantAccountMapper).insert(account);
        when(merchantAccountMapper.findByMerchantId(2L)).thenReturn(account);
        assertThat(repository.findByMerchantId(2L)).contains(account);
        when(merchantAccountMapper.updateBalance(account)).thenReturn(1);
        assertThat(repository.updateBalance(account)).isTrue();
    }

    @Test
    void findByMerchantIdEmptyWhenMissing() {
        when(merchantAccountMapper.findByMerchantId(99L)).thenReturn(null);
        assertThat(repository.findByMerchantId(99L)).isEmpty();
    }

    @Test
    void updateBalanceFalseWhenNoRowUpdated() {
        MerchantAccount account = MerchantAccount.create(2L);
        when(merchantAccountMapper.updateBalance(account)).thenReturn(0);
        assertThat(repository.updateBalance(account)).isFalse();
    }
}
