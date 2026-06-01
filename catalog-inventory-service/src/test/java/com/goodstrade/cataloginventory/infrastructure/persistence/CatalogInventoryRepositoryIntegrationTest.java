package com.goodstrade.cataloginventory.infrastructure.persistence;

import com.goodstrade.cataloginventory.application.command.CreateProductCommand;
import com.goodstrade.cataloginventory.application.service.CatalogInventoryApplicationService;
import com.goodstrade.cataloginventory.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class CatalogInventoryRepositoryIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private CatalogInventoryApplicationService applicationService;

    @Test
    void createProductPersistsImmutablePrice() {
        CreateProductCommand command = new CreateProductCommand();
        command.setSku("INT-SKU");
        command.setName("Item");
        command.setPrice(new BigDecimal("12.34"));
        command.setInitialQuantity(10);
        var dto = applicationService.createProduct(99L, command);
        assertThat(dto.getPrice()).isEqualByComparingTo("12.34");

        var loaded = applicationService.getProduct(99L, "INT-SKU");
        assertThat(loaded.getPrice()).isEqualByComparingTo("12.34");
    }
}
