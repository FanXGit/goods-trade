package com.goodstrade.merchant.interfaces.rest;

import com.goodstrade.common.exception.GlobalExceptionHandler;
import com.goodstrade.merchant.application.command.CreateMerchantCommand;
import com.goodstrade.merchant.application.dto.MerchantDto;
import com.goodstrade.merchant.application.service.MerchantApplicationService;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class MerchantControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private MerchantApplicationService merchantApplicationService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new MerchantController(merchantApplicationService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void createMerchant() throws Exception {
        when(merchantApplicationService.createMerchant(any()))
                .thenReturn(MerchantDto.builder().id(1L).name("Shop").build());
        CreateMerchantCommand command = new CreateMerchantCommand();
        command.setName("Shop");
        mockMvc.perform(post("/api/v1/merchants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Shop"));
    }

    @Test
    void getMerchant() {
        when(merchantApplicationService.getMerchant(1L))
                .thenReturn(MerchantDto.builder().id(1L).name("Shop").build());
        assertThat(new MerchantController(merchantApplicationService).get(1L).getData().getId()).isEqualTo(1L);
    }
}
