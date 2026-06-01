package com.goodstrade.order.infrastructure.persistence;

import com.goodstrade.order.domain.model.Order;
import com.goodstrade.order.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryImpl implements OrderRepository {

    private final OrderMapper orderMapper;

    @Override
    public Order save(Order order) {
        orderMapper.insert(order);
        return order;
    }

    @Override
    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(orderMapper.findById(id));
    }

    @Override
    public Optional<Order> findByIdempotencyKey(String idempotencyKey) {
        return Optional.ofNullable(orderMapper.findByIdempotencyKey(idempotencyKey));
    }

    @Override
    public List<Order> findByUserId(Long userId) {
        return orderMapper.findByUserId(userId);
    }

    @Override
    public boolean updateStatus(Order order) {
        return orderMapper.updateStatus(order) > 0;
    }

    @Override
    public BigDecimal sumPaidAmountByMerchantAndDateRange(Long merchantId, LocalDateTime start, LocalDateTime end) {
        return orderMapper.sumPaidAmountByMerchantAndDateRange(merchantId, start, end);
    }
}
