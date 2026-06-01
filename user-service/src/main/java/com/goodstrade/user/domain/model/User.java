package com.goodstrade.user.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class User {

    private Long id;
    private String username;
    private LocalDateTime createdAt;

    public static User create(String username) {
        return User.builder()
                .username(username)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
