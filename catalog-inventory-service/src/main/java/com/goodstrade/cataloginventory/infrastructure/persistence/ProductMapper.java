package com.goodstrade.cataloginventory.infrastructure.persistence;

import com.goodstrade.cataloginventory.catalog.domain.model.Product;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProductMapper {

    @Insert("INSERT INTO products (merchant_id, sku, name, price, created_at) VALUES (#{merchantId}, #{sku}, #{name}, #{price}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Product product);

    @Select("SELECT id, merchant_id AS merchantId, sku, name, price, created_at AS createdAt FROM products WHERE merchant_id = #{merchantId} AND sku = #{sku}")
    Product findByMerchantIdAndSku(@Param("merchantId") Long merchantId, @Param("sku") String sku);

    @Select("SELECT id, merchant_id AS merchantId, sku, name, price, created_at AS createdAt FROM products WHERE merchant_id = #{merchantId}")
    List<Product> findByMerchantId(Long merchantId);
}
