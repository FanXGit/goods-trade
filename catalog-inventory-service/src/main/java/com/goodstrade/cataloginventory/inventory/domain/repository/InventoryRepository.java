package com.goodstrade.cataloginventory.inventory.domain.repository;

import com.goodstrade.cataloginventory.inventory.domain.model.Inventory;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository {

    Inventory save(Inventory inventory);

    Optional<Inventory> findByMerchantIdAndSku(Long merchantId, String sku);

    List<Inventory> findByMerchantId(Long merchantId);

    boolean updateQuantity(Inventory inventory);
}
