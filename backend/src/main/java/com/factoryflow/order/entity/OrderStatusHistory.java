package com.factoryflow.order.entity;

import com.factoryflow.common.domain.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "order_status_history")
public class OrderStatusHistory extends BaseAuditableEntity {

    @Column(name = "order_id", nullable = false)
    private UUID orderId;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 50)
    private OrderStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, length = 50)
    private OrderStatus toStatus;

    @Column(name = "changed_by")
    private UUID changedBy;

    @Column(columnDefinition = "TEXT")
    private String reason;

    protected OrderStatusHistory() {
        super();
    }

    private OrderStatusHistory(
            UUID id,
            UUID orderId,
            OrderStatus fromStatus,
            OrderStatus toStatus,
            UUID changedBy,
            String reason
    ) {
        super(id);
        this.orderId = orderId;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.changedBy = changedBy;
        this.reason = reason;
    }

    public static OrderStatusHistory create(
            UUID orderId,
            OrderStatus fromStatus,
            OrderStatus toStatus,
            UUID changedBy,
            String reason
    ) {
        if (toStatus == null) {
            throw new IllegalArgumentException("Target order status is required.");
        }

        return new OrderStatusHistory(
                UUID.randomUUID(),
                orderId,
                fromStatus,
                toStatus,
                changedBy,
                reason
        );
    }

    public UUID getOrderId() {
        return orderId;
    }

    public OrderStatus getFromStatus() {
        return fromStatus;
    }

    public OrderStatus getToStatus() {
        return toStatus;
    }

    public UUID getChangedBy() {
        return changedBy;
    }

    public String getReason() {
        return reason;
    }
}
