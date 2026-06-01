package com.goodstrade.account.infrastructure.idempotency;

import com.goodstrade.account.application.dto.AccountDto;
import com.goodstrade.account.support.AbstractIntegrationTest;
import com.goodstrade.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IdempotencyServiceTest extends AbstractIntegrationTest {

    @Autowired
    private IdempotencyService idempotencyService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Test
    void executeCachesResult() {
        AtomicInteger counter = new AtomicInteger();
        AccountDto dto = AccountDto.builder().ownerId(1L).balance(new BigDecimal("1.00")).build();
        AccountDto first = idempotencyService.execute("key-1", AccountDto.class, () -> {
            counter.incrementAndGet();
            return dto;
        });
        AccountDto second = idempotencyService.execute("key-1", AccountDto.class, () -> {
            counter.incrementAndGet();
            return AccountDto.builder().ownerId(2L).balance(BigDecimal.TEN).build();
        });
        assertThat(first.getOwnerId()).isEqualTo(1L);
        assertThat(second.getOwnerId()).isEqualTo(1L);
        assertThat(counter).hasValue(1);
    }

    @Test
    void executeThrowsOnCorruptCache() {
        redisTemplate.opsForValue().set("idempotency:bad-key", "not-json");
        assertThatThrownBy(() -> idempotencyService.execute("bad-key", AccountDto.class,
                () -> AccountDto.builder().ownerId(1L).balance(BigDecimal.ONE).build()))
                .isInstanceOf(BusinessException.class);
    }
}
