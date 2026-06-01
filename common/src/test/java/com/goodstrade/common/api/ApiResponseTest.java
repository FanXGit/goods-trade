package com.goodstrade.common.api;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ApiResponseTest {

    @Test
    void successWithData() {
        ApiResponse<String> response = ApiResponse.success("ok");
        assertThat(response.getCode()).isZero();
        assertThat(response.getMessage()).isEqualTo("success");
        assertThat(response.getData()).isEqualTo("ok");
    }

    @Test
    void successWithoutData() {
        ApiResponse<Void> response = ApiResponse.success();
        assertThat(response.getData()).isNull();
    }

    @Test
    void error() {
        ApiResponse<Void> response = ApiResponse.error(1, "fail");
        assertThat(response.getCode()).isEqualTo(1);
        assertThat(response.getMessage()).isEqualTo("fail");
    }

    @Test
    void lombokConstructors() {
        ApiResponse<String> empty = new ApiResponse<>();
        assertThat(empty.getCode()).isZero();
        ApiResponse<String> full = new ApiResponse<>(1, "m", "d");
        assertThat(full.getData()).isEqualTo("d");
    }
}
