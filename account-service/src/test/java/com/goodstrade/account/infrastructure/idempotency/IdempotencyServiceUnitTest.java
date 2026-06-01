package com.goodstrade.account.infrastructure.idempotency;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.goodstrade.account.application.dto.AccountDto;
import com.goodstrade.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IdempotencyServiceUnitTest {

    @Mock
    private StringRedisTemplate redisTemplate;
    @Mock
    private ValueOperations<String, String> valueOperations;
    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private IdempotencyService idempotencyService;

    @Test
    void executeReturnsCachedValue() throws Exception {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        AccountDto dto = AccountDto.builder().ownerId(1L).balance(new BigDecimal("1.00")).build();
        when(valueOperations.get("idempotency:key")).thenReturn("cached");
        when(objectMapper.readValue("cached", AccountDto.class)).thenReturn(dto);
        assertThat(idempotencyService.execute("key", AccountDto.class,
                () -> AccountDto.builder().ownerId(9L).balance(BigDecimal.TEN).build()).getOwnerId()).isEqualTo(1L);
    }

    @Test
    void executeStoresResult() throws Exception {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(anyString())).thenReturn(null);
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");
        AccountDto dto = AccountDto.builder().ownerId(1L).balance(BigDecimal.ONE).build();
        assertThat(idempotencyService.execute("new-key", AccountDto.class, () -> dto).getOwnerId()).isEqualTo(1L);
        verify(valueOperations).set(startsWith("idempotency:"), eq("{}"), any());
    }

    @Test
    void executeThrowsOnCorruptCache() throws Exception {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("idempotency:bad")).thenReturn("{");
        when(objectMapper.readValue("{", AccountDto.class)).thenThrow(new JsonProcessingException("bad") {});
        assertThatThrownBy(() -> idempotencyService.execute("bad", AccountDto.class,
                () -> AccountDto.builder().ownerId(1L).balance(BigDecimal.ONE).build()))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void executeThrowsOnWriteFailure() throws Exception {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(anyString())).thenReturn(null);
        when(objectMapper.writeValueAsString(any())).thenThrow(new JsonProcessingException("bad") {});
        assertThatThrownBy(() -> idempotencyService.execute("write-fail", AccountDto.class,
                () -> AccountDto.builder().ownerId(1L).balance(BigDecimal.ONE).build()))
                .isInstanceOf(BusinessException.class);
    }
}
