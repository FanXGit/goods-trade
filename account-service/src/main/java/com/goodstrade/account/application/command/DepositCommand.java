package com.goodstrade.account.application.command;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DepositCommand {

    @NotNull
    private BigDecimal amount;
}
