package com.goodstrade.order.infrastructure.persistence;

import com.goodstrade.common.order.OrderStatus;
import com.goodstrade.order.domain.model.Order;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrderMapper {

    @Insert("INSERT INTO orders (user_id, merchant_id, sku, quantity, unit_price, total_amount, status, idempotency_key, created_at, updated_at) " +
            "VALUES (#{userId}, #{merchantId}, #{sku}, #{quantity}, #{unitPrice}, #{totalAmount}, #{status}, #{idempotencyKey}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Order order);

    @Select("SELECT id, user_id AS userId, merchant_id AS merchantId, sku, quantity, unit_price AS unitPrice, " +
            "total_amount AS totalAmount, status, idempotency_key AS idempotencyKey, created_at AS createdAt, updated_at AS updatedAt " +
            "FROM orders WHERE id = #{id}")
    @Results(id = "orderMap", value = {
            @Result(property = "status", column = "status", javaType = OrderStatus.class)
    })
    Order findById(Long id);

    @Select("SELECT id, user_id AS userId, merchant_id AS merchantId, sku, quantity, unit_price AS unitPrice, " +
            "total_amount AS totalAmount, status, idempotency_key AS idempotencyKey, created_at AS createdAt, updated_at AS updatedAt " +
            "FROM orders WHERE idempotency_key = #{idempotencyKey}")
    @ResultMap("orderMap")
    Order findByIdempotencyKey(String idempotencyKey);

    @Select("SELECT id, user_id AS userId, merchant_id AS merchantId, sku, quantity, unit_price AS unitPrice, " +
            "total_amount AS totalAmount, status, idempotency_key AS idempotencyKey, created_at AS createdAt, updated_at AS updatedAt " +
            "FROM orders WHERE user_id = #{userId} ORDER BY id DESC")
    @ResultMap("orderMap")
    List<Order> findByUserId(Long userId);

    @Update("UPDATE orders SET status = #{status}, updated_at = #{updatedAt} WHERE id = #{id}")
    int updateStatus(Order order);

    @Select("SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE merchant_id = #{merchantId} AND status = 'PAID' " +
            "AND updated_at >= #{start} AND updated_at < #{end}")
    BigDecimal sumPaidAmountByMerchantAndDateRange(@Param("merchantId") Long merchantId,
                                                   @Param("start") LocalDateTime start,
                                                   @Param("end") LocalDateTime end);
}
