package com.goodstrade.user.application.service;

import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.common.exception.ErrorCode;
import com.goodstrade.user.application.command.CreateUserCommand;
import com.goodstrade.user.application.dto.UserDto;
import com.goodstrade.user.domain.model.User;
import com.goodstrade.user.domain.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserApplicationServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserApplicationService userApplicationService;

    @Test
    void createUserSavesAndReturnsDto() {
        CreateUserCommand command = new CreateUserCommand();
        command.setUsername("alice");
        User saved = User.builder().id(1L).username("alice").build();
        when(userRepository.save(any(User.class))).thenReturn(saved);

        UserDto result = userApplicationService.createUser(command);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getUsername()).isEqualTo("alice");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void getUserNotFoundThrows() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> userApplicationService.getUser(99L))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo(ErrorCode.NOT_FOUND.getCode());
    }

    @Test
    void getUserReturnsDto() {
        User user = User.builder().id(1L).username("alice").build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        assertThat(userApplicationService.getUser(1L).getUsername()).isEqualTo("alice");
    }
}
