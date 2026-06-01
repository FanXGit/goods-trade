package com.goodstrade.settlement.infrastructure.persistence;

import com.goodstrade.settlement.domain.model.SettlementDiscrepancy;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SettlementDiscrepancyMapper {

    @Insert("INSERT INTO settlement_discrepancies (report_id, merchant_id, sold_amount, user_debit_amount, diff_amount, reason, created_at) " +
            "VALUES (#{reportId}, #{merchantId}, #{soldAmount}, #{userDebitAmount}, #{diffAmount}, #{reason}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(SettlementDiscrepancy discrepancy);

    @Select("SELECT id, report_id AS reportId, merchant_id AS merchantId, sold_amount AS soldAmount, " +
            "user_debit_amount AS userDebitAmount, diff_amount AS diffAmount, reason, created_at AS createdAt " +
            "FROM settlement_discrepancies WHERE merchant_id = #{merchantId} ORDER BY id DESC")
    List<SettlementDiscrepancy> findByMerchantId(Long merchantId);
}
