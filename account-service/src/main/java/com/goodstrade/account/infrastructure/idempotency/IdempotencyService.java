package com.goodstrade.account.infrastructure.idempotency;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.function.Supplier;

@Component
@RequiredArgsConstructor
public class IdempotencyService {

    private static final Duration TTL = Duration.ofHours(24);
    private static final String PREFIX = "idempotency:";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public <T> T execute(String key, Class<T> type, Supplier<T> action) {
        String redisKey = PREFIX + key;
        String cached = redisTemplate.opsForValue().get(redisKey);
        if (cached != null) {
            try {
                return objectMapper.readValue(cached, type);
            } catch (JsonProcessingException e) {
                throw new BusinessException(ErrorCode.IDEMPOTENCY_CONFLICT);
            }
        }
        T result = action.get();
        try {
            redisTemplate.opsForValue().set(redisKey, objectMapper.writeValueAsString(result), TTL);
        } catch (JsonProcessingException e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "幂等缓存失败");
        }
        return result;
    }
}
