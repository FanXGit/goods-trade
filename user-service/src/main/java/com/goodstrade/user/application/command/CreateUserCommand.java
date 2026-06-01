package com.goodstrade.user.application.command;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateUserCommand {

    @NotBlank
    private String username;
}
