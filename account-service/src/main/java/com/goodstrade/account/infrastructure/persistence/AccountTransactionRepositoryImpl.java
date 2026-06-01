package com.goodstrade.account.infrastructure.persistence;

import com.goodstrade.account.domain.model.AccountTransaction;
import com.goodstrade.account.domain.repository.AccountTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class AccountTransactionRepositoryImpl implements AccountTransactionRepository {

    private final AccountTransactionMapper accountTransactionMapper;

    @Override
    public AccountTransaction save(AccountTransaction transaction) {
        accountTransactionMapper.insert(transaction);
        return transaction;
    }

    @Override
    public BigDecimal sumUserDebitByMerchantAndDateRange(Long merchantId, LocalDateTime start, LocalDateTime end) {
        return accountTransactionMapper.sumUserDebitByMerchantAndDateRange(merchantId, start, end);
    }

    @Override
    public List<AccountTransaction> findByMerchantIdAndDateRange(Long merchantId, LocalDateTime start, LocalDateTime end) {
        return accountTransactionMapper.findByMerchantIdAndDateRange(merchantId, start, end);
    }
}
