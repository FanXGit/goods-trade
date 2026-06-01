package com.goodstrade.user.application.dto;

import com.goodstrade.user.domain.model.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class UserDtoTest {

    @Test
    void fromMapsAllFields() {
        User user = User.builder()
                .id(1L)
                .username("bob")
                .createdAt(LocalDateTime.of(2024, 1, 1, 12, 0))
                .build();
        UserDto dto = UserDto.from(user);
        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getUsername()).isEqualTo("bob");
        assertThat(dto.getCreatedAt()).isEqualTo(user.getCreatedAt());
    }

    @Test
    void builderCoversAllFields() {
        var now = LocalDateTime.now();
        UserDto dto = UserDto.builder().id(2L).username("x").createdAt(now).build();
        assertThat(dto.getId()).isEqualTo(2L);
        assertThat(dto.getCreatedAt()).isEqualTo(now);
    }
}
