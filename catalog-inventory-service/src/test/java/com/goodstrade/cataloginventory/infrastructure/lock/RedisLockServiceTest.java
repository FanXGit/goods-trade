package com.goodstrade.cataloginventory.infrastructure.lock;

import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.cataloginventory.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RedisLockServiceTest extends AbstractIntegrationTest {

    @Autowired
    private RedisLockService redisLockService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Test
    void executeWithLockRunsAction() {
        AtomicBoolean ran = new AtomicBoolean(false);
        String result = redisLockService.executeWithLock("lock:test:1", () -> {
            ran.set(true);
            return "ok";
        });
        assertThat(ran).isTrue();
        assertThat(result).isEqualTo("ok");
        assertThat(redisTemplate.hasKey("lock:test:1")).isFalse();
    }

    @Test
    void executeWithLockFailsWhenAlreadyLocked() {
        redisTemplate.opsForValue().set("lock:test:2", "other");
        assertThatThrownBy(() -> redisLockService.executeWithLock("lock:test:2", () -> "x"))
                .isInstanceOf(BusinessException.class);
    }
}
