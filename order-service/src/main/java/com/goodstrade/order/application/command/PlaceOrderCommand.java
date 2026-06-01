package com.goodstrade.order.application.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PlaceOrderCommand {

    @NotNull
    private Long merchantId;

    @NotBlank
    private String sku;

    @Min(1)
    private int quantity;
}
