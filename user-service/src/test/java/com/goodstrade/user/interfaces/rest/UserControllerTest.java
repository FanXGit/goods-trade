package com.goodstrade.user.interfaces.rest;

import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.common.exception.ErrorCode;
import com.goodstrade.common.exception.GlobalExceptionHandler;
import com.goodstrade.user.application.command.CreateUserCommand;
import com.goodstrade.user.application.dto.UserDto;
import com.goodstrade.user.application.service.UserApplicationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private UserApplicationService userApplicationService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new UserController(userApplicationService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void createUserReturns201() throws Exception {
        UserDto dto = UserDto.builder().id(1L).username("alice").build();
        when(userApplicationService.createUser(any(CreateUserCommand.class))).thenReturn(dto);

        CreateUserCommand command = new CreateUserCommand();
        command.setUsername("alice");
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.username").value("alice"));
    }

    @Test
    void getUserReturnsDto() {
        when(userApplicationService.getUser(1L)).thenReturn(UserDto.builder().id(1L).username("alice").build());
        var response = new UserController(userApplicationService).get(1L);
        assertThat(response.getData().getUsername()).isEqualTo("alice");
    }

    @Test
    void getUserNotFoundPropagates() {
        when(userApplicationService.getUser(99L))
                .thenThrow(new BusinessException(ErrorCode.NOT_FOUND, "用户不存在"));
        assertThatThrownBy(() -> new UserController(userApplicationService).get(99L))
                .isInstanceOf(BusinessException.class);
    }
}
