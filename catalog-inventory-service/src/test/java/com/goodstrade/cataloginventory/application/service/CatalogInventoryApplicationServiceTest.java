package com.goodstrade.cataloginventory.application.service;

import com.goodstrade.cataloginventory.application.command.AdjustInventoryCommand;
import com.goodstrade.cataloginventory.application.command.CreateProductCommand;
import com.goodstrade.cataloginventory.application.command.RestockCommand;
import com.goodstrade.cataloginventory.catalog.domain.model.Product;
import com.goodstrade.cataloginventory.catalog.domain.repository.ProductRepository;
import com.goodstrade.cataloginventory.infrastructure.lock.RedisLockService;
import com.goodstrade.cataloginventory.inventory.domain.model.Inventory;
import com.goodstrade.cataloginventory.inventory.domain.repository.InventoryRepository;
import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.common.exception.ErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CatalogInventoryApplicationServiceTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private InventoryRepository inventoryRepository;
    @Mock
    private RedisLockService redisLockService;

    @InjectMocks
    private CatalogInventoryApplicationService service;

    @Test
    void createProductDuplicateSku() {
        CreateProductCommand command = new CreateProductCommand();
        command.setSku("SKU");
        command.setName("N");
        command.setPrice(BigDecimal.ONE);
        command.setInitialQuantity(1);
        when(productRepository.findByMerchantIdAndSku(1L, "SKU"))
                .thenReturn(Optional.of(Product.create(1L, "SKU", "N", BigDecimal.ONE)));
        assertThatThrownBy(() -> service.createProduct(1L, command))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo(ErrorCode.DUPLICATE_SKU.getCode());
    }

    @Test
    void createProductSuccess() {
        CreateProductCommand command = new CreateProductCommand();
        command.setSku("SKU");
        command.setName("N");
        command.setPrice(BigDecimal.TEN);
        command.setInitialQuantity(5);
        when(productRepository.findByMerchantIdAndSku(1L, "SKU")).thenReturn(Optional.empty());
        when(productRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(inventoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        assertThat(service.createProduct(1L, command).getSku()).isEqualTo("SKU");
    }

    @Test
    void getProductSuccess() {
        Product product = Product.create(1L, "SKU", "N", BigDecimal.ONE);
        Inventory inventory = Inventory.create(1L, "SKU", 7);
        when(productRepository.findByMerchantIdAndSku(1L, "SKU")).thenReturn(Optional.of(product));
        when(inventoryRepository.findByMerchantIdAndSku(1L, "SKU")).thenReturn(Optional.of(inventory));
        assertThat(service.getProduct(1L, "SKU").getQuantity()).isEqualTo(7);
    }

    @Test
    void getProductNotFound() {
        when(productRepository.findByMerchantIdAndSku(1L, "X")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getProduct(1L, "X")).isInstanceOf(BusinessException.class);
    }

    @Test
    void getProductInventoryMissing() {
        when(productRepository.findByMerchantIdAndSku(1L, "SKU"))
                .thenReturn(Optional.of(Product.create(1L, "SKU", "N", BigDecimal.ONE)));
        when(inventoryRepository.findByMerchantIdAndSku(1L, "SKU")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getProduct(1L, "SKU")).isInstanceOf(BusinessException.class);
    }

    @Test
    void listProductsWithAndWithoutInventory() {
        Product product = Product.create(1L, "SKU", "N", BigDecimal.ONE);
        when(productRepository.findByMerchantId(1L)).thenReturn(List.of(product));
        when(inventoryRepository.findByMerchantIdAndSku(1L, "SKU"))
                .thenReturn(Optional.of(Inventory.create(1L, "SKU", 3)));
        assertThat(service.listProducts(1L)).hasSize(1);

        when(inventoryRepository.findByMerchantIdAndSku(1L, "SKU")).thenReturn(Optional.empty());
        assertThat(service.listProducts(1L).get(0).getQuantity()).isZero();
    }

    @Test
    void restockNotFoundProduct() {
        RestockCommand command = new RestockCommand();
        command.setSku("SKU");
        command.setQuantity(1);
        when(productRepository.findByMerchantIdAndSku(1L, "SKU")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.restock(1L, command)).isInstanceOf(BusinessException.class);
    }

    @Test
    void restockUpdateFails() {
        RestockCommand command = new RestockCommand();
        command.setSku("SKU");
        command.setQuantity(1);
        when(productRepository.findByMerchantIdAndSku(1L, "SKU"))
                .thenReturn(Optional.of(Product.create(1L, "SKU", "N", BigDecimal.ONE)));
        Inventory inventory = Inventory.create(1L, "SKU", 1);
        when(inventoryRepository.findByMerchantIdAndSku(1L, "SKU")).thenReturn(Optional.of(inventory));
        when(inventoryRepository.updateQuantity(inventory)).thenReturn(false);
        assertThatThrownBy(() -> service.restock(1L, command)).isInstanceOf(BusinessException.class);
    }

    @Test
    void restockSuccess() {
        RestockCommand command = new RestockCommand();
        command.setSku("SKU");
        command.setQuantity(2);
        when(productRepository.findByMerchantIdAndSku(1L, "SKU"))
                .thenReturn(Optional.of(Product.create(1L, "SKU", "N", BigDecimal.ONE)));
        Inventory inventory = Inventory.create(1L, "SKU", 1);
        when(inventoryRepository.findByMerchantIdAndSku(1L, "SKU")).thenReturn(Optional.of(inventory));
        when(inventoryRepository.updateQuantity(inventory)).thenReturn(true);
        assertThat(service.restock(1L, command).getQuantity()).isEqualTo(3);
    }

    @Test
    void listInventory() {
        when(inventoryRepository.findByMerchantId(1L))
                .thenReturn(List.of(Inventory.create(1L, "SKU", 1)));
        assertThat(service.listInventory(1L)).hasSize(1);
    }

    @Test
    void decreaseInventoryNotFound() {
        AdjustInventoryCommand command = new AdjustInventoryCommand();
        command.setSku("SKU");
        command.setQuantity(1);
        when(redisLockService.executeWithLock(anyString(), any()))
                .thenAnswer(inv -> ((java.util.function.Supplier<?>) inv.getArgument(1)).get());
        when(inventoryRepository.findByMerchantIdAndSku(1L, "SKU")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.decreaseInventory(1L, command))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void decreaseInventoryUpdateFails() {
        AdjustInventoryCommand command = new AdjustInventoryCommand();
        command.setSku("SKU");
        command.setQuantity(1);
        Inventory inventory = Inventory.create(1L, "SKU", 5);
        when(redisLockService.executeWithLock(anyString(), any()))
                .thenAnswer(inv -> ((java.util.function.Supplier<?>) inv.getArgument(1)).get());
        when(inventoryRepository.findByMerchantIdAndSku(1L, "SKU")).thenReturn(Optional.of(inventory));
        when(inventoryRepository.updateQuantity(inventory)).thenReturn(false);
        assertThatThrownBy(() -> service.decreaseInventory(1L, command))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void decreaseInventoryUsesLock() {
        AdjustInventoryCommand command = new AdjustInventoryCommand();
        command.setSku("SKU");
        command.setQuantity(1);
        Inventory inventory = Inventory.create(1L, "SKU", 5);
        when(redisLockService.executeWithLock(anyString(), any()))
                .thenAnswer(inv -> ((java.util.function.Supplier<?>) inv.getArgument(1)).get());
        when(inventoryRepository.findByMerchantIdAndSku(1L, "SKU")).thenReturn(Optional.of(inventory));
        when(inventoryRepository.updateQuantity(inventory)).thenReturn(true);
        assertThat(service.decreaseInventory(1L, command).getQuantity()).isEqualTo(4);
    }

    @Test
    void increaseInventoryNotFound() {
        AdjustInventoryCommand command = new AdjustInventoryCommand();
        command.setSku("SKU");
        command.setQuantity(1);
        when(inventoryRepository.findByMerchantIdAndSku(1L, "SKU")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.increaseInventory(1L, command)).isInstanceOf(BusinessException.class);
    }

    @Test
    void increaseInventoryUpdateFails() {
        AdjustInventoryCommand command = new AdjustInventoryCommand();
        command.setSku("SKU");
        command.setQuantity(1);
        Inventory inventory = Inventory.create(1L, "SKU", 1);
        when(inventoryRepository.findByMerchantIdAndSku(1L, "SKU")).thenReturn(Optional.of(inventory));
        when(inventoryRepository.updateQuantity(inventory)).thenReturn(false);
        assertThatThrownBy(() -> service.increaseInventory(1L, command)).isInstanceOf(BusinessException.class);
    }

    @Test
    void increaseInventorySuccess() {
        AdjustInventoryCommand command = new AdjustInventoryCommand();
        command.setSku("SKU");
        command.setQuantity(2);
        Inventory inventory = Inventory.create(1L, "SKU", 1);
        when(inventoryRepository.findByMerchantIdAndSku(1L, "SKU")).thenReturn(Optional.of(inventory));
        when(inventoryRepository.updateQuantity(inventory)).thenReturn(true);
        assertThat(service.increaseInventory(1L, command).getQuantity()).isEqualTo(3);
        verify(inventoryRepository).updateQuantity(inventory);
    }
}
