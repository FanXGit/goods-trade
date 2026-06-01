package com.goodstrade.user.interfaces.rest;

import com.goodstrade.common.api.ApiResponse;
import com.goodstrade.user.application.command.CreateUserCommand;
import com.goodstrade.user.application.dto.UserDto;
import com.goodstrade.user.application.service.UserApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserApplicationService userApplicationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserDto> create(@Valid @RequestBody CreateUserCommand command) {
        return ApiResponse.success(userApplicationService.createUser(command));
    }

    @GetMapping("/{userId}")
    public ApiResponse<UserDto> get(@PathVariable Long userId) {
        return ApiResponse.success(userApplicationService.getUser(userId));
    }
}
