package com.goodstrade.account.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JacksonConfigTest {

    @Test
    void providesObjectMapper() {
        assertThat(new JacksonConfig().objectMapper()).isInstanceOf(ObjectMapper.class);
    }
}
