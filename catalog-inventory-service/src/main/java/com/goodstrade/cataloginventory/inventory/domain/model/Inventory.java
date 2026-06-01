package com.goodstrade.cataloginventory.inventory.domain.model;

import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.common.exception.ErrorCode;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class Inventory {

    private Long id;
    private Long merchantId;
    private String sku;
    private int quantity;
    private int version;

    public static Inventory create(Long merchantId, String sku, int initialQuantity) {
        return Inventory.builder()
                .merchantId(merchantId)
                .sku(sku)
                .quantity(initialQuantity)
                .version(0)
                .build();
    }

    public void increase(int amount) {
        if (amount <= 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "补货数量必须大于0");
        }
        this.quantity += amount;
    }

    public void decrease(int amount) {
        if (amount <= 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "扣减数量必须大于0");
        }
        if (this.quantity < amount) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_INVENTORY);
        }
        this.quantity -= amount;
    }
}
