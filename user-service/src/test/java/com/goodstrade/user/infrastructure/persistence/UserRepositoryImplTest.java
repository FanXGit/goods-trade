package com.goodstrade.user.infrastructure.persistence;

import com.goodstrade.user.domain.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserRepositoryImplTest {

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserRepositoryImpl userRepository;

    @Test
    void saveDelegatesToMapper() {
        User user = User.create("bob");
        assertThat(userRepository.save(user)).isSameAs(user);
        verify(userMapper).insert(user);
    }

    @Test
    void findByIdReturnsOptional() {
        User user = User.builder().id(1L).username("bob").build();
        when(userMapper.findById(1L)).thenReturn(user);
        assertThat(userRepository.findById(1L)).contains(user);
        when(userMapper.findById(2L)).thenReturn(null);
        assertThat(userRepository.findById(2L)).isEmpty();
    }
}
