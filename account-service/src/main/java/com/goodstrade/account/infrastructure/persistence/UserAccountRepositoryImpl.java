package com.goodstrade.account.infrastructure.persistence;

import com.goodstrade.account.domain.model.UserAccount;
import com.goodstrade.account.domain.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserAccountRepositoryImpl implements UserAccountRepository {

    private final UserAccountMapper userAccountMapper;

    @Override
    public UserAccount save(UserAccount account) {
        userAccountMapper.insert(account);
        return account;
    }

    @Override
    public Optional<UserAccount> findByUserId(Long userId) {
        return Optional.ofNullable(userAccountMapper.findByUserId(userId));
    }

    @Override
    public boolean updateBalance(UserAccount account) {
        return userAccountMapper.updateBalance(account) > 0;
    }
}
