package com.goodstrade.user.domain.repository;

import com.goodstrade.user.domain.model.User;

import java.util.Optional;

public interface UserRepository {

    User save(User user);

    Optional<User> findById(Long id);
}
