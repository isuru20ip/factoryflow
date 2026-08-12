package com.factoryflow.fulfillment.entity;

import com.factoryflow.common.domain.BaseAuditableEntity;
import com.factoryflow.exception.ConflictException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "shipments")
public class Shipment extends BaseAuditableEntity {

    @Column(name = "order_id", nullable = false, unique = true)
    private UUID orderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ShipmentStatus status;

    @Column(length = 100)
    private String courier;

    @Column(name = "tracking_number", length = 100)
    private String trackingNumber;

    @Column(name = "dispatched_at")
    private Instant dispatchedAt;

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    @Column(name = "proof_of_delivery_url", columnDefinition = "TEXT")
    private String proofOfDeliveryUrl;

    protected Shipment() {
        super();
    }

    private Shipment(UUID id, UUID orderId) {
        super(id);
        this.orderId = orderId;
        this.status = ShipmentStatus.PENDING;
    }

    public static Shipment create(UUID orderId) {
        return new Shipment(UUID.randomUUID(), orderId);
    }

    public void dispatch(String courier, String trackingNumber) {
        if (status != ShipmentStatus.PENDING) {
            throw new ConflictException("Only pending shipments can be dispatched.");
        }

        this.courier = courier;
        this.trackingNumber = trackingNumber;
        this.dispatchedAt = Instant.now();
        this.status = ShipmentStatus.DISPATCHED_TO_COURIER;
    }

    public void markInTransit() {
        if (status != ShipmentStatus.DISPATCHED_TO_COURIER) {
            throw new ConflictException("Only dispatched shipments can move in transit.");
        }

        this.status = ShipmentStatus.IN_TRANSIT;
    }

    public void deliver(String proofOfDeliveryUrl) {
        if (status != ShipmentStatus.IN_TRANSIT) {
            throw new ConflictException("Only in-transit shipments can be delivered.");
        }

        this.deliveredAt = Instant.now();
        this.proofOfDeliveryUrl = proofOfDeliveryUrl;
        this.status = ShipmentStatus.DELIVERED;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public String getCourier() {
        return courier;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public Instant getDispatchedAt() {
        return dispatchedAt;
    }

    public Instant getDeliveredAt() {
        return deliveredAt;
    }

    public String getProofOfDeliveryUrl() {
        return proofOfDeliveryUrl;
    }
}
