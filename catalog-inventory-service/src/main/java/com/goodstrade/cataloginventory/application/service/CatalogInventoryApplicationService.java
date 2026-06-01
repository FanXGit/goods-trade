package com.goodstrade.cataloginventory.application.service;

import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.common.exception.ErrorCode;
import com.goodstrade.cataloginventory.application.command.AdjustInventoryCommand;
import com.goodstrade.cataloginventory.application.command.CreateProductCommand;
import com.goodstrade.cataloginventory.application.command.RestockCommand;
import com.goodstrade.cataloginventory.application.dto.InventoryDto;
import com.goodstrade.cataloginventory.application.dto.ProductDto;
import com.goodstrade.cataloginventory.catalog.domain.model.Product;
import com.goodstrade.cataloginventory.catalog.domain.repository.ProductRepository;
import com.goodstrade.cataloginventory.infrastructure.lock.RedisLockService;
import com.goodstrade.cataloginventory.inventory.domain.model.Inventory;
import com.goodstrade.cataloginventory.inventory.domain.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CatalogInventoryApplicationService {

    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final RedisLockService redisLockService;

    @Transactional
    public ProductDto createProduct(Long merchantId, CreateProductCommand command) {
        productRepository.findByMerchantIdAndSku(merchantId, command.getSku())
                .ifPresent(p -> {
                    throw new BusinessException(ErrorCode.DUPLICATE_SKU);
                });
        Product product = Product.create(merchantId, command.getSku(), command.getName(), command.getPrice());
        productRepository.save(product);
        Inventory inventory = Inventory.create(merchantId, command.getSku(), command.getInitialQuantity());
        inventoryRepository.save(inventory);
        return ProductDto.from(product, inventory);
    }

    @Transactional(readOnly = true)
    public ProductDto getProduct(Long merchantId, String sku) {
        Product product = productRepository.findByMerchantIdAndSku(merchantId, sku)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "商品不存在"));
        Inventory inventory = inventoryRepository.findByMerchantIdAndSku(merchantId, sku)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "库存不存在"));
        return ProductDto.from(product, inventory);
    }

    @Transactional(readOnly = true)
    public List<ProductDto> listProducts(Long merchantId) {
        return productRepository.findByMerchantId(merchantId).stream()
                .map(product -> {
                    Inventory inventory = inventoryRepository.findByMerchantIdAndSku(merchantId, product.getSku())
                            .orElse(null);
                    return ProductDto.from(product, inventory);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public InventoryDto restock(Long merchantId, RestockCommand command) {
        productRepository.findByMerchantIdAndSku(merchantId, command.getSku())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "商品不存在"));
        Inventory inventory = inventoryRepository.findByMerchantIdAndSku(merchantId, command.getSku())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "库存不存在"));
        inventory.increase(command.getQuantity());
        if (!inventoryRepository.updateQuantity(inventory)) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "库存更新失败");
        }
        return InventoryDto.from(inventory);
    }

    @Transactional(readOnly = true)
    public List<InventoryDto> listInventory(Long merchantId) {
        return inventoryRepository.findByMerchantId(merchantId).stream()
                .map(InventoryDto::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public InventoryDto decreaseInventory(Long merchantId, AdjustInventoryCommand command) {
        String lockKey = "inventory:" + merchantId + ":" + command.getSku();
        return redisLockService.executeWithLock(lockKey, () -> {
            Inventory inventory = inventoryRepository.findByMerchantIdAndSku(merchantId, command.getSku())
                    .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "库存不存在"));
            inventory.decrease(command.getQuantity());
            if (!inventoryRepository.updateQuantity(inventory)) {
                throw new BusinessException(ErrorCode.INTERNAL_ERROR, "库存更新失败");
            }
            return InventoryDto.from(inventory);
        });
    }

    @Transactional
    public InventoryDto increaseInventory(Long merchantId, AdjustInventoryCommand command) {
        Inventory inventory = inventoryRepository.findByMerchantIdAndSku(merchantId, command.getSku())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "库存不存在"));
        inventory.increase(command.getQuantity());
        if (!inventoryRepository.updateQuantity(inventory)) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "库存更新失败");
        }
        return InventoryDto.from(inventory);
    }
}
