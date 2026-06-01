package com.goodstrade.order.infrastructure.persistence;

import com.goodstrade.common.order.OrderStatus;
import org.apache.ibatis.type.JdbcType;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrderStatusTypeHandlerTest {

    private final OrderStatusTypeHandler handler = new OrderStatusTypeHandler();

    @Test
    void setNonNullParameter() throws Exception {
        PreparedStatement ps = Mockito.mock(PreparedStatement.class);
        handler.setNonNullParameter(ps, 1, OrderStatus.PAID, JdbcType.VARCHAR);
        verify(ps).setString(1, "PAID");
    }

    @Test
    void getNullableResults() throws Exception {
        ResultSet rs = Mockito.mock(ResultSet.class);
        when(rs.getString("status")).thenReturn("PAID");
        assertThat(handler.getNullableResult(rs, "status")).isEqualTo(OrderStatus.PAID);

        when(rs.getString(1)).thenReturn(null);
        assertThat(handler.getNullableResult(rs, 1)).isNull();

        CallableStatement cs = Mockito.mock(CallableStatement.class);
        when(cs.getString(1)).thenReturn("CANCELLED");
        assertThat(handler.getNullableResult(cs, 1)).isEqualTo(OrderStatus.CANCELLED);
    }
}
