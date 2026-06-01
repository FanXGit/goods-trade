package com.goodstrade.cataloginventory.interfaces.internal;

import com.goodstrade.cataloginventory.application.command.AdjustInventoryCommand;
import com.goodstrade.cataloginventory.application.dto.InventoryDto;
import com.goodstrade.cataloginventory.application.dto.ProductDto;
import com.goodstrade.cataloginventory.application.service.CatalogInventoryApplicationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InternalCatalogInventoryControllerTest {

    @Mock
    private CatalogInventoryApplicationService applicationService;

    @InjectMocks
    private InternalCatalogInventoryController controller;

    @Test
    void internalEndpoints() {
        when(applicationService.getProduct(1L, "SKU"))
                .thenReturn(ProductDto.builder().sku("SKU").name("N").price(BigDecimal.ONE).quantity(1).build());
        assertThat(controller.getProduct(1L, "SKU").getData().getSku()).isEqualTo("SKU");

        when(applicationService.decreaseInventory(eq(1L), any()))
                .thenReturn(InventoryDto.builder().sku("SKU").quantity(1).build());
        AdjustInventoryCommand decrease = new AdjustInventoryCommand();
        decrease.setSku("SKU");
        decrease.setQuantity(1);
        assertThat(controller.decrease(1L, decrease).getData().getQuantity()).isEqualTo(1);

        when(applicationService.increaseInventory(eq(1L), any()))
                .thenReturn(InventoryDto.builder().sku("SKU").quantity(2).build());
        AdjustInventoryCommand increase = new AdjustInventoryCommand();
        increase.setSku("SKU");
        increase.setQuantity(1);
        assertThat(controller.increase(1L, increase).getData().getQuantity()).isEqualTo(2);
    }
}
