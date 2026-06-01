package com.goodstrade.user.infrastructure.persistence;

import com.goodstrade.user.domain.model.User;
import com.goodstrade.user.domain.repository.UserRepository;
import com.goodstrade.user.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class UserRepositoryIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void saveAndFindById() {
        User saved = userRepository.save(User.create("integration-user"));
        assertThat(saved.getId()).isNotNull();

        User found = userRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getUsername()).isEqualTo("integration-user");
        assertThat(found.getCreatedAt()).isNotNull();
    }

    @Test
    void findByIdReturnsEmptyWhenMissing() {
        assertThat(userRepository.findById(999999L)).isEmpty();
    }
}
