package com.goodstrade.cataloginventory.infrastructure.persistence;

import com.goodstrade.cataloginventory.inventory.domain.model.Inventory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryRepositoryImplTest {

    @Mock
    private InventoryMapper inventoryMapper;

    @InjectMocks
    private InventoryRepositoryImpl inventoryRepository;

    @Test
    void crudOperations() {
        Inventory inventory = Inventory.create(1L, "SKU", 5);
        assertThat(inventoryRepository.save(inventory)).isSameAs(inventory);
        verify(inventoryMapper).insert(inventory);

        when(inventoryMapper.findByMerchantIdAndSku(1L, "SKU")).thenReturn(inventory);
        assertThat(inventoryRepository.findByMerchantIdAndSku(1L, "SKU")).contains(inventory);

        when(inventoryMapper.findByMerchantId(1L)).thenReturn(List.of(inventory));
        assertThat(inventoryRepository.findByMerchantId(1L)).hasSize(1);

        when(inventoryMapper.updateQuantity(inventory)).thenReturn(1);
        assertThat(inventoryRepository.updateQuantity(inventory)).isTrue();
    }
}
