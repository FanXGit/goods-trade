package com.goodstrade.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    NOT_FOUND(404, "资源不存在"),
    BAD_REQUEST(400, "请求参数错误"),
    INSUFFICIENT_BALANCE(4001, "余额不足"),
    INSUFFICIENT_INVENTORY(4002, "库存不足"),
    INVALID_ORDER_STATE(4003, "订单状态不允许此操作"),
    DUPLICATE_SKU(4004, "SKU已存在"),
    IDEMPOTENCY_CONFLICT(4005, "幂等键冲突"),
    INTERNAL_ERROR(500, "系统内部错误");

    private final int code;
    private final String message;
}
