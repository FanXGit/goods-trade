package com.goodstrade.settlement.infrastructure.lock;

import com.goodstrade.settlement.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;

class SettlementLockServiceTest extends AbstractIntegrationTest {

    @Autowired
    private SettlementLockService settlementLockService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Test
    void executeWithLockRunsAction() {
        AtomicBoolean ran = new AtomicBoolean(false);
        settlementLockService.executeWithLock("settlement:lock:1", () -> ran.set(true));
        assertThat(ran).isTrue();
    }

    @Test
    void executeWithLockSkipsWhenNotAcquired() {
        redisTemplate.opsForValue().set("settlement:lock:2", "other");
        AtomicBoolean ran = new AtomicBoolean(false);
        settlementLockService.executeWithLock("settlement:lock:2", () -> ran.set(true));
        assertThat(ran).isFalse();
    }
}
