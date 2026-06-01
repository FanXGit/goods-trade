package com.goodstrade.account.domain.repository;

import com.goodstrade.account.domain.model.UserAccount;

import java.util.Optional;

public interface UserAccountRepository {

    UserAccount save(UserAccount account);

    Optional<UserAccount> findByUserId(Long userId);

    boolean updateBalance(UserAccount account);
}
