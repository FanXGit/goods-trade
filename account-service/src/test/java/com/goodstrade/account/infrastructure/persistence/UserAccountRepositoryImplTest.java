package com.goodstrade.account.infrastructure.persistence;

import com.goodstrade.account.domain.model.UserAccount;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserAccountRepositoryImplTest {

    @Mock
    private UserAccountMapper userAccountMapper;

    @InjectMocks
    private UserAccountRepositoryImpl repository;

    @Test
    void operations() {
        UserAccount account = UserAccount.create(1L);
        assertThat(repository.save(account)).isSameAs(account);
        verify(userAccountMapper).insert(account);
        when(userAccountMapper.findByUserId(1L)).thenReturn(account);
        assertThat(repository.findByUserId(1L)).contains(account);
        when(userAccountMapper.updateBalance(account)).thenReturn(1);
        assertThat(repository.updateBalance(account)).isTrue();
    }

    @Test
    void findByUserIdEmptyWhenMissing() {
        when(userAccountMapper.findByUserId(99L)).thenReturn(null);
        assertThat(repository.findByUserId(99L)).isEmpty();
    }

    @Test
    void updateBalanceFalseWhenNoRowUpdated() {
        UserAccount account = UserAccount.create(1L);
        when(userAccountMapper.updateBalance(account)).thenReturn(0);
        assertThat(repository.updateBalance(account)).isFalse();
    }
}
