package com.goodstrade.cataloginventory.infrastructure.lock;

import com.goodstrade.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RedisLockServiceUnitTest {

    @Mock
    private StringRedisTemplate redisTemplate;
    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private RedisLockService redisLockService;

    @Test
    void executeWithLockAcquiresAndReleases() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        ArgumentCaptor<String> tokenCaptor = ArgumentCaptor.forClass(String.class);
        when(valueOperations.setIfAbsent(eq("lock-key"), tokenCaptor.capture(), any())).thenReturn(true);
        when(valueOperations.get("lock-key")).thenAnswer(inv -> tokenCaptor.getValue());

        assertThat(redisLockService.executeWithLock("lock-key", () -> "ok")).isEqualTo("ok");
        verify(redisTemplate).delete("lock-key");
    }

    @Test
    void executeWithLockDoesNotDeleteWhenTokenMismatch() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(eq("lock-key"), anyString(), any())).thenReturn(true);
        when(valueOperations.get("lock-key")).thenReturn("other-token");

        assertThat(redisLockService.executeWithLock("lock-key", () -> "ok")).isEqualTo("ok");
        verify(redisTemplate, never()).delete("lock-key");
    }

    @Test
    void executeWithLockFailsWhenNotAcquired() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(anyString(), anyString(), any())).thenReturn(false);
        assertThatThrownBy(() -> redisLockService.executeWithLock("busy", () -> "x"))
                .isInstanceOf(BusinessException.class);
    }
}
