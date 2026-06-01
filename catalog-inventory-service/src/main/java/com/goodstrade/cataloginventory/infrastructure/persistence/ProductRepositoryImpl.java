package com.goodstrade.cataloginventory.infrastructure.persistence;

import com.goodstrade.cataloginventory.catalog.domain.model.Product;
import com.goodstrade.cataloginventory.catalog.domain.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ProductRepositoryImpl implements ProductRepository {

    private final ProductMapper productMapper;

    @Override
    public Product save(Product product) {
        productMapper.insert(product);
        return product;
    }

    @Override
    public Optional<Product> findByMerchantIdAndSku(Long merchantId, String sku) {
        return Optional.ofNullable(productMapper.findByMerchantIdAndSku(merchantId, sku));
    }

    @Override
    public List<Product> findByMerchantId(Long merchantId) {
        return productMapper.findByMerchantId(merchantId);
    }
}
