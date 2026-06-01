package com.goodstrade.account.application.command;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentCommand {

    @NotNull
    private Long merchantId;

    @NotNull
    private Long orderId;

    @NotNull
    private BigDecimal amount;
}
