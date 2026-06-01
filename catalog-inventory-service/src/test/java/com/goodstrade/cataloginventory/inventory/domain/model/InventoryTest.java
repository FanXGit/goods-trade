package com.goodstrade.cataloginventory.inventory.domain.model;

import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.common.exception.ErrorCode;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InventoryTest {

    @Test
    void createSetsFields() {
        Inventory inventory = Inventory.create(1L, "SKU", 10);
        assertThat(inventory.getQuantity()).isEqualTo(10);
        assertThat(inventory.getVersion()).isZero();
    }

    @Test
    void increaseRejectsNonPositive() {
        Inventory inventory = Inventory.create(1L, "SKU", 5);
        assertThatThrownBy(() -> inventory.increase(0))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo(ErrorCode.BAD_REQUEST.getCode());
    }

    @Test
    void decreaseRejectsInsufficient() {
        Inventory inventory = Inventory.create(1L, "SKU", 2);
        assertThatThrownBy(() -> inventory.decrease(3))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo(ErrorCode.INSUFFICIENT_INVENTORY.getCode());
    }

    @Test
    void decreaseRejectsNonPositive() {
        Inventory inventory = Inventory.create(1L, "SKU", 2);
        assertThatThrownBy(() -> inventory.decrease(0))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void increaseAndDecrease() {
        Inventory inventory = Inventory.create(1L, "SKU", 5);
        inventory.increase(3);
        assertThat(inventory.getQuantity()).isEqualTo(8);
        inventory.decrease(2);
        assertThat(inventory.getQuantity()).isEqualTo(6);
    }

    @Test
    void builderSetsFields() {
        Inventory inventory = Inventory.builder().id(1L).merchantId(2L).sku("S").quantity(4).version(1).build();
        assertThat(inventory.getVersion()).isEqualTo(1);
        assertThat(inventory.getMerchantId()).isEqualTo(2L);
        assertThat(inventory.getId()).isEqualTo(1L);
        assertThat(Inventory.builder().sku("S").toString()).contains("S");
    }
}
