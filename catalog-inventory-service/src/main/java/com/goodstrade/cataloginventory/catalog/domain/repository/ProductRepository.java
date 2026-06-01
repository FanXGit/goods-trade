package com.goodstrade.cataloginventory.catalog.domain.repository;

import com.goodstrade.cataloginventory.catalog.domain.model.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {

    Product save(Product product);

    Optional<Product> findByMerchantIdAndSku(Long merchantId, String sku);

    List<Product> findByMerchantId(Long merchantId);
}
