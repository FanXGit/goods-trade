package com.goodstrade.account.domain.repository;

import com.goodstrade.account.domain.model.AccountTransaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface AccountTransactionRepository {

    AccountTransaction save(AccountTransaction transaction);

    BigDecimal sumUserDebitByMerchantAndDateRange(Long merchantId, LocalDateTime start, LocalDateTime end);

    List<AccountTransaction> findByMerchantIdAndDateRange(Long merchantId, LocalDateTime start, LocalDateTime end);
}
