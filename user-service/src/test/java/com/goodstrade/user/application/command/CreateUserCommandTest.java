package com.goodstrade.user.application.command;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CreateUserCommandTest {

    @Test
    void accessorsAndLombokMethods() {
        CreateUserCommand command = new CreateUserCommand();
        command.setUsername("alice");
        assertThat(command.getUsername()).isEqualTo("alice");
        CreateUserCommand other = new CreateUserCommand();
        other.setUsername("alice");
        assertThat(command).isEqualTo(other).hasSameHashCodeAs(other);
        assertThat(command.toString()).contains("alice");
    }
}
