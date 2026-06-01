package com.goodstrade.common.money;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyUtilsTest {

    @Test
    void normalize() {
        assertThat(MoneyUtils.normalize(new BigDecimal("10.005"))).isEqualByComparingTo("10.01");
    }

    @Test
    void normalizeNull() {
        assertThatThrownBy(() -> MoneyUtils.normalize(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void multiply() {
        assertThat(MoneyUtils.multiply(new BigDecimal("9.99"), 3)).isEqualByComparingTo("29.97");
    }
}
