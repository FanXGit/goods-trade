package com.goodstrade.cataloginventory.infrastructure.persistence;

import com.goodstrade.cataloginventory.catalog.domain.model.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductRepositoryImplTest {

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductRepositoryImpl productRepository;

    @Test
    void crudOperations() {
        Product product = Product.create(1L, "SKU", "N", BigDecimal.ONE);
        assertThat(productRepository.save(product)).isSameAs(product);
        verify(productMapper).insert(product);

        when(productMapper.findByMerchantIdAndSku(1L, "SKU")).thenReturn(product);
        assertThat(productRepository.findByMerchantIdAndSku(1L, "SKU")).contains(product);

        when(productMapper.findByMerchantId(1L)).thenReturn(List.of(product));
        assertThat(productRepository.findByMerchantId(1L)).hasSize(1);
    }
}
