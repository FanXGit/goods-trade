package com.goodstrade.merchant.application.command;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CreateMerchantCommandTest {

    @Test
    void lombokMethods() {
        CreateMerchantCommand command = new CreateMerchantCommand();
        command.setName("shop");
        assertThat(command.getName()).isEqualTo("shop");
        assertThat(command.toString()).contains("shop");
    }
}
