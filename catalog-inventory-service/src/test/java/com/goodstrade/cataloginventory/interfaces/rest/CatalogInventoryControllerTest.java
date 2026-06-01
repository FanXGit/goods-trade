package com.goodstrade.cataloginventory.interfaces.rest;

import com.goodstrade.cataloginventory.application.command.CreateProductCommand;
import com.goodstrade.cataloginventory.application.command.RestockCommand;
import com.goodstrade.cataloginventory.application.dto.InventoryDto;
import com.goodstrade.cataloginventory.application.dto.ProductDto;
import com.goodstrade.cataloginventory.application.service.CatalogInventoryApplicationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CatalogInventoryControllerTest {

    @Mock
    private CatalogInventoryApplicationService applicationService;

    @InjectMocks
    private CatalogInventoryController controller;

    @Test
    void endpointsDelegateToService() {
        ProductDto product = ProductDto.builder().sku("SKU").name("N").price(BigDecimal.ONE).quantity(1).build();
        when(applicationService.createProduct(eq(1L), any())).thenReturn(product);
        CreateProductCommand create = new CreateProductCommand();
        create.setSku("SKU");
        create.setName("N");
        create.setPrice(BigDecimal.ONE);
        create.setInitialQuantity(1);
        assertThat(controller.createProduct(1L, create).getData().getSku()).isEqualTo("SKU");

        when(applicationService.listProducts(1L)).thenReturn(List.of(product));
        assertThat(controller.listProducts(1L).getData()).hasSize(1);

        when(applicationService.getProduct(1L, "SKU")).thenReturn(product);
        assertThat(controller.getProduct(1L, "SKU").getData().getSku()).isEqualTo("SKU");

        InventoryDto inventory = InventoryDto.builder().sku("SKU").quantity(5).build();
        when(applicationService.restock(eq(1L), any())).thenReturn(inventory);
        RestockCommand restock = new RestockCommand();
        restock.setSku("SKU");
        restock.setQuantity(2);
        assertThat(controller.restock(1L, restock).getData().getQuantity()).isEqualTo(5);

        when(applicationService.listInventory(1L)).thenReturn(List.of(inventory));
        assertThat(controller.listInventory(1L).getData()).hasSize(1);
    }
}
