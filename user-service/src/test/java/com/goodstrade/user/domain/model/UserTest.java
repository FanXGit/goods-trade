package com.goodstrade.user.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserTest {

    @Test
    void createSetsUsernameAndCreatedAt() {
        User user = User.create("alice");
        assertThat(user.getUsername()).isEqualTo("alice");
        assertThat(user.getCreatedAt()).isNotNull();
        assertThat(user.getId()).isNull();
    }

    @Test
    void builderSetsAllFields() {
        var now = java.time.LocalDateTime.now();
        User user = User.builder().id(1L).username("bob").createdAt(now).build();
        assertThat(user.getId()).isEqualTo(1L);
        assertThat(user.getUsername()).isEqualTo("bob");
        assertThat(user.getCreatedAt()).isEqualTo(now);
    }
}
