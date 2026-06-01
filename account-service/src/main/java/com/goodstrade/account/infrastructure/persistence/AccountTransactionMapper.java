package com.goodstrade.account.infrastructure.persistence;

import com.goodstrade.account.domain.model.AccountTransaction;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface AccountTransactionMapper {

    @Insert("INSERT INTO account_transactions (account_type, account_owner_id, merchant_id, order_id, type, amount, created_at) " +
            "VALUES (#{accountType}, #{accountOwnerId}, #{merchantId}, #{orderId}, #{type}, #{amount}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(AccountTransaction transaction);

    @Select("SELECT COALESCE(SUM(amount), 0) FROM account_transactions " +
            "WHERE merchant_id = #{merchantId} AND type = 'DEBIT' AND created_at >= #{start} AND created_at < #{end}")
    BigDecimal sumUserDebitByMerchantAndDateRange(@Param("merchantId") Long merchantId,
                                                  @Param("start") LocalDateTime start,
                                                  @Param("end") LocalDateTime end);

    @Select("SELECT id, account_type AS accountType, account_owner_id AS accountOwnerId, merchant_id AS merchantId, " +
            "order_id AS orderId, type, amount, created_at AS createdAt FROM account_transactions " +
            "WHERE merchant_id = #{merchantId} AND created_at >= #{start} AND created_at < #{end}")
    List<AccountTransaction> findByMerchantIdAndDateRange(@Param("merchantId") Long merchantId,
                                                          @Param("start") LocalDateTime start,
                                                          @Param("end") LocalDateTime end);
}
