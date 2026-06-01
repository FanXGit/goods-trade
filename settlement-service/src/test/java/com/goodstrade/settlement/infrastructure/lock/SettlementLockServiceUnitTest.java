package com.goodstrade.settlement.infrastructure.lock;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SettlementLockServiceUnitTest {

    @Mock
    private StringRedisTemplate redisTemplate;
    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private SettlementLockService settlementLockService;

    @Test
    void executeWithLockRunsAndReleases() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        ArgumentCaptor<String> tokenCaptor = ArgumentCaptor.forClass(String.class);
        when(valueOperations.setIfAbsent(eq("k"), tokenCaptor.capture(), any())).thenReturn(true);
        when(valueOperations.get("k")).thenAnswer(inv -> tokenCaptor.getValue());
        AtomicBoolean ran = new AtomicBoolean();
        settlementLockService.executeWithLock("k", () -> ran.set(true));
        assertThat(ran).isTrue();
        verify(redisTemplate).delete("k");
    }

    @Test
    void executeWithLockSkipsWhenNotAcquired() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(anyString(), anyString(), any())).thenReturn(false);
        AtomicBoolean ran = new AtomicBoolean(true);
        settlementLockService.executeWithLock("k", () -> ran.set(false));
        assertThat(ran).isTrue();
    }
}
