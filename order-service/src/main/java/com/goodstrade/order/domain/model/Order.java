package com.goodstrade.order.domain.model;

import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.common.exception.ErrorCode;
import com.goodstrade.common.money.MoneyUtils;
import com.goodstrade.common.order.OrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class Order {

    private Long id;
    private Long userId;
    private Long merchantId;
    private String sku;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private String idempotencyKey;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static Order create(Long userId, Long merchantId, String sku, int quantity,
                               BigDecimal unitPrice, String idempotencyKey) {
        if (quantity <= 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "购买数量必须大于0");
        }
        LocalDateTime now = LocalDateTime.now();
        return Order.builder()
                .userId(userId)
                .merchantId(merchantId)
                .sku(sku)
                .quantity(quantity)
                .unitPrice(MoneyUtils.normalize(unitPrice))
                .totalAmount(MoneyUtils.multiply(unitPrice, quantity))
                .status(OrderStatus.PENDING_PAYMENT)
                .idempotencyKey(idempotencyKey)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public void markPaid() {
        if (this.status != OrderStatus.PENDING_PAYMENT) {
            throw new BusinessException(ErrorCode.INVALID_ORDER_STATE);
        }
        this.status = OrderStatus.PAID;
        this.updatedAt = LocalDateTime.now();
    }

    public void cancel() {
        if (this.status != OrderStatus.PENDING_PAYMENT) {
            throw new BusinessException(ErrorCode.INVALID_ORDER_STATE, "仅待支付订单可取消");
        }
        this.status = OrderStatus.CANCELLED;
        this.updatedAt = LocalDateTime.now();
    }

    public void refund() {
        if (this.status != OrderStatus.PAID) {
            throw new BusinessException(ErrorCode.INVALID_ORDER_STATE, "仅已支付订单可退款");
        }
        this.status = OrderStatus.REFUNDED;
        this.updatedAt = LocalDateTime.now();
    }
}
