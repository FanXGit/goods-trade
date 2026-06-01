package com.goodstrade.account.infrastructure.persistence;

import com.goodstrade.account.domain.model.MerchantAccount;
import com.goodstrade.account.domain.repository.MerchantAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MerchantAccountRepositoryImpl implements MerchantAccountRepository {

    private final MerchantAccountMapper merchantAccountMapper;

    @Override
    public MerchantAccount save(MerchantAccount account) {
        merchantAccountMapper.insert(account);
        return account;
    }

    @Override
    public Optional<MerchantAccount> findByMerchantId(Long merchantId) {
        return Optional.ofNullable(merchantAccountMapper.findByMerchantId(merchantId));
    }

    @Override
    public boolean updateBalance(MerchantAccount account) {
        return merchantAccountMapper.updateBalance(account) > 0;
    }
}
