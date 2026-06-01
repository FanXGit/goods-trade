package com.goodstrade.merchant.application.command;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateMerchantCommand {

    @NotBlank
    private String name;
}
