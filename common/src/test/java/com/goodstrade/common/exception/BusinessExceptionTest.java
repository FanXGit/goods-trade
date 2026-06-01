package com.goodstrade.common.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BusinessExceptionTest {

    @Test
    void fromErrorCode() {
        BusinessException ex = new BusinessException(ErrorCode.NOT_FOUND);
        assertThat(ex.getCode()).isEqualTo(404);
        assertThat(ex.getMessage()).isEqualTo("资源不存在");
    }

    @Test
    void fromErrorCodeWithMessage() {
        BusinessException ex = new BusinessException(ErrorCode.BAD_REQUEST, "custom");
        assertThat(ex.getCode()).isEqualTo(400);
        assertThat(ex.getMessage()).isEqualTo("custom");
    }

    @Test
    void fromCodeAndMessage() {
        BusinessException ex = new BusinessException(999, "x");
        assertThat(ex.getCode()).isEqualTo(999);
    }
}
