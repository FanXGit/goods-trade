package com.goodstrade.cataloginventory.infrastructure.persistence;

import com.goodstrade.cataloginventory.inventory.domain.model.Inventory;
import com.goodstrade.cataloginventory.inventory.domain.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class InventoryRepositoryImpl implements InventoryRepository {

    private final InventoryMapper inventoryMapper;

    @Override
    public Inventory save(Inventory inventory) {
        inventoryMapper.insert(inventory);
        return inventory;
    }

    @Override
    public Optional<Inventory> findByMerchantIdAndSku(Long merchantId, String sku) {
        return Optional.ofNullable(inventoryMapper.findByMerchantIdAndSku(merchantId, sku));
    }

    @Override
    public List<Inventory> findByMerchantId(Long merchantId) {
        return inventoryMapper.findByMerchantId(merchantId);
    }

    @Override
    public boolean updateQuantity(Inventory inventory) {
        return inventoryMapper.updateQuantity(inventory) > 0;
    }
}
