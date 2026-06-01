package com.goodstrade.account.infrastructure.persistence;

import com.goodstrade.account.domain.model.MerchantAccount;
import org.apache.ibatis.annotations.*;

@Mapper
public interface MerchantAccountMapper {

    @Insert("INSERT INTO merchant_accounts (merchant_id, balance, version) VALUES (#{merchantId}, #{balance}, #{version})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(MerchantAccount account);

    @Select("SELECT id, merchant_id AS merchantId, balance, version FROM merchant_accounts WHERE merchant_id = #{merchantId}")
    MerchantAccount findByMerchantId(Long merchantId);

    @Update("UPDATE merchant_accounts SET balance = #{balance}, version = version + 1 WHERE id = #{id} AND version = #{version}")
    int updateBalance(MerchantAccount account);
}
