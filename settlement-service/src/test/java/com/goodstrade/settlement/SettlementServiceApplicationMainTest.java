package com.goodstrade.settlement;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;

class SettlementServiceApplicationMainTest {

    @Test
    void mainStartsSpringApplication() {
        try (MockedStatic<SpringApplication> spring = mockStatic(SpringApplication.class)) {
            spring.when(() -> SpringApplication.run(eq(SettlementServiceApplication.class), eq(new String[]{})))
                    .thenReturn(null);
            SettlementServiceApplication.main(new String[]{});
        }
    }
}
