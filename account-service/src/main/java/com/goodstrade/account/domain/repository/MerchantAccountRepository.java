package com.goodstrade.account.domain.repository;

import com.goodstrade.account.domain.model.MerchantAccount;

import java.util.Optional;

public interface MerchantAccountRepository {

    MerchantAccount save(MerchantAccount account);

    Optional<MerchantAccount> findByMerchantId(Long merchantId);

    boolean updateBalance(MerchantAccount account);
}
