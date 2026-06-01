package com.goodstrade.cataloginventory.infrastructure.lock;

import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.UUID;
import java.util.function.Supplier;

@Component
@RequiredArgsConstructor
public class RedisLockService {

    private static final Duration LOCK_TTL = Duration.ofSeconds(10);

    private final StringRedisTemplate redisTemplate;

    public <T> T executeWithLock(String key, Supplier<T> action) {
        String token = UUID.randomUUID().toString();
        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(key, token, LOCK_TTL);
        if (!Boolean.TRUE.equals(acquired)) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "获取锁失败");
        }
        try {
            return action.get();
        } finally {
            String value = redisTemplate.opsForValue().get(key);
            if (token.equals(value)) {
                redisTemplate.delete(key);
            }
        }
    }
}
