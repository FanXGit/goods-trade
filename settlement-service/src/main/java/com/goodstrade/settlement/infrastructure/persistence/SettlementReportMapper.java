package com.goodstrade.settlement.infrastructure.persistence;

import com.goodstrade.settlement.domain.model.SettlementReport;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface SettlementReportMapper {

    @Insert("INSERT INTO settlement_reports (merchant_id, settlement_date, sold_amount, user_debit_amount, matched, created_at) " +
            "VALUES (#{merchantId}, #{settlementDate}, #{soldAmount}, #{userDebitAmount}, #{matched}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(SettlementReport report);

    @Select("SELECT id, merchant_id AS merchantId, settlement_date AS settlementDate, sold_amount AS soldAmount, " +
            "user_debit_amount AS userDebitAmount, matched, created_at AS createdAt " +
            "FROM settlement_reports WHERE merchant_id = #{merchantId} AND settlement_date = #{date}")
    SettlementReport findByMerchantIdAndDate(@Param("merchantId") Long merchantId, @Param("date") LocalDate date);

    @Select("SELECT id, merchant_id AS merchantId, settlement_date AS settlementDate, sold_amount AS soldAmount, " +
            "user_debit_amount AS userDebitAmount, matched, created_at AS createdAt " +
            "FROM settlement_reports WHERE merchant_id = #{merchantId} ORDER BY settlement_date DESC")
    List<SettlementReport> findByMerchantId(Long merchantId);
}
