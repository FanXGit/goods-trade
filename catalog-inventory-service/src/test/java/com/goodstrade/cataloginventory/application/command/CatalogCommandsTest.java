package com.goodstrade.cataloginventory.application.command;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class CatalogCommandsTest {

    @Test
    void createProductCommand() {
        CreateProductCommand command = new CreateProductCommand();
        command.setSku("SKU");
        command.setName("N");
        command.setPrice(BigDecimal.ONE);
        command.setInitialQuantity(5);
        assertThat(command.getSku()).isEqualTo("SKU");
        assertThat(command.toString()).contains("SKU");
    }

    @Test
    void restockAndAdjustCommands() {
        RestockCommand restock = new RestockCommand();
        restock.setSku("SKU");
        restock.setQuantity(2);
        assertThat(restock.getQuantity()).isEqualTo(2);

        AdjustInventoryCommand adjust = new AdjustInventoryCommand();
        adjust.setSku("SKU");
        adjust.setQuantity(1);
        assertThat(adjust.getSku()).isEqualTo("SKU");
    }
}
