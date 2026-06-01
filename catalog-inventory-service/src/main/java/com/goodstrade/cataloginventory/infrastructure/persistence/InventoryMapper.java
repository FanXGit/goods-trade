package com.goodstrade.cataloginventory.infrastructure.persistence;

import com.goodstrade.cataloginventory.inventory.domain.model.Inventory;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface InventoryMapper {

    @Insert("INSERT INTO inventories (merchant_id, sku, quantity, version) VALUES (#{merchantId}, #{sku}, #{quantity}, #{version})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Inventory inventory);

    @Select("SELECT id, merchant_id AS merchantId, sku, quantity, version FROM inventories WHERE merchant_id = #{merchantId} AND sku = #{sku}")
    Inventory findByMerchantIdAndSku(@Param("merchantId") Long merchantId, @Param("sku") String sku);

    @Select("SELECT id, merchant_id AS merchantId, sku, quantity, version FROM inventories WHERE merchant_id = #{merchantId}")
    List<Inventory> findByMerchantId(Long merchantId);

    @Update("UPDATE inventories SET quantity = #{quantity}, version = version + 1 WHERE id = #{id} AND version = #{version}")
    int updateQuantity(Inventory inventory);
}
