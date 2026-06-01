package com.goodstrade.merchant.interfaces.internal;

import com.goodstrade.merchant.infrastructure.persistence.MerchantMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class InternalMerchantControllerTest {

    @Mock
    private MerchantMapper merchantMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new InternalMerchantController(merchantMapper)).build();
    }

    @Test
    void listIds() throws Exception {
        when(merchantMapper.findAllIds()).thenReturn(List.of(1L, 2L));
        mockMvc.perform(get("/internal/merchants/ids"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0]").value(1));
    }
}
