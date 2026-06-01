package com.goodstrade.account;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;

class AccountServiceApplicationMainTest {

    @Test
    void mainStartsSpringApplication() {
        try (MockedStatic<SpringApplication> spring = mockStatic(SpringApplication.class)) {
            spring.when(() -> SpringApplication.run(eq(AccountServiceApplication.class), eq(new String[]{})))
                    .thenReturn(null);
            AccountServiceApplication.main(new String[]{});
        }
    }
}
