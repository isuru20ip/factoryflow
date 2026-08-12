package com.factoryflow.order.entity;

public enum OrderStatus {
    ORDER_PLACED,
    CREDIT_PENDING,
    QUEUED_IN_PRODUCTION,
    READY_FOR_PICKING,
    PACKED,
    DISPATCHED_TO_COURIER,
    IN_TRANSIT,
    DELIVERED,
    CANCELLED
}
