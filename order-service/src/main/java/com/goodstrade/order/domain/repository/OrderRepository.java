package com.goodstrade.order.domain.repository;

import com.goodstrade.order.domain.model.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(Long id);

    Optional<Order> findByIdempotencyKey(String idempotencyKey);

    List<Order> findByUserId(Long userId);

    boolean updateStatus(Order order);

    BigDecimal sumPaidAmountByMerchantAndDateRange(Long merchantId, LocalDateTime start, LocalDateTime end);
}
