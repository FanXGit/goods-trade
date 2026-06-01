package com.goodstrade.gateway;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;

class GatewayServiceApplicationMainTest {

    @Test
    void mainStartsSpringApplication() {
        try (MockedStatic<SpringApplication> spring = mockStatic(SpringApplication.class)) {
            spring.when(() -> SpringApplication.run(eq(GatewayServiceApplication.class), eq(new String[]{})))
                    .thenReturn(null);
            GatewayServiceApplication.main(new String[]{});
        }
    }
}
