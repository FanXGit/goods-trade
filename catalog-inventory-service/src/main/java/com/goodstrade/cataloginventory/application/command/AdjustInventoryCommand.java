package com.goodstrade.cataloginventory.application.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AdjustInventoryCommand {

    @NotBlank
    private String sku;

    @Min(1)
    private int quantity;
}
