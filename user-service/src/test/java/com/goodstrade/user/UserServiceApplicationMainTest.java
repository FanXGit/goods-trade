package com.goodstrade.user;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;

class UserServiceApplicationMainTest {

    @Test
    void mainStartsSpringApplication() {
        try (MockedStatic<SpringApplication> spring = mockStatic(SpringApplication.class)) {
            spring.when(() -> SpringApplication.run(eq(UserServiceApplication.class), eq(new String[]{})))
                    .thenReturn(null);
            UserServiceApplication.main(new String[]{});
            spring.verify(() -> SpringApplication.run(eq(UserServiceApplication.class), eq(new String[]{})));
        }
    }
}
