package com.factoryflow.credit.entity;

import com.factoryflow.common.domain.BaseAuditableEntity;
import com.factoryflow.exception.BadRequestException;
import com.factoryflow.exception.ConflictException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "credit_requests")
public class CreditRequest extends BaseAuditableEntity {

    @Column(name = "buyer_id", nullable = false)
    private UUID buyerId;

    @Column(name = "order_id")
    private UUID orderId;

    @Column(name = "requested_amount_minor", nullable = false)
    private long requestedAmountMinor;

    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private CreditRequestStatus status;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Column(name = "requested_at", nullable = false)
    private Instant requestedAt;

    @Column(name = "decided_at")
    private Instant decidedAt;

    @Column(name = "decided_by")
    private UUID decidedBy;

    protected CreditRequest() {
        super();
    }

    private CreditRequest(
            UUID id,
            UUID buyerId,
            UUID orderId,
            long requestedAmountMinor,
            String currency,
            String reason
    ) {
        super(id);
        this.buyerId = buyerId;
        this.orderId = orderId;
        this.requestedAmountMinor = requestedAmountMinor;
        this.currency = currency;
        this.status = CreditRequestStatus.PENDING;
        this.reason = reason;
        this.requestedAt = Instant.now();
    }

    public static CreditRequest create(
            UUID buyerId,
            UUID orderId,
            long requestedAmountMinor,
            String currency,
            String reason
    ) {
        if (requestedAmountMinor <= 0) {
            throw new BadRequestException("Requested credit amount must be positive.");
        }

        return new CreditRequest(
                UUID.randomUUID(),
                buyerId,
                orderId,
                requestedAmountMinor,
                currency,
                reason
        );
    }

    public void approve(UUID decidedBy) {
        if (status != CreditRequestStatus.PENDING) {
            throw new ConflictException("Credit request has already been decided.");
        }

        this.status = CreditRequestStatus.APPROVED;
        this.decidedAt = Instant.now();
        this.decidedBy = decidedBy;
    }

    public void reject(UUID decidedBy) {
        if (status != CreditRequestStatus.PENDING) {
            throw new ConflictException("Credit request has already been decided.");
        }

        this.status = CreditRequestStatus.REJECTED;
        this.decidedAt = Instant.now();
        this.decidedBy = decidedBy;
    }

    public UUID getBuyerId() {
        return buyerId;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public long getRequestedAmountMinor() {
        return requestedAmountMinor;
    }

    public String getCurrency() {
        return currency;
    }

    public CreditRequestStatus getStatus() {
        return status;
    }

    public String getReason() {
        return reason;
    }

    public Instant getRequestedAt() {
        return requestedAt;
    }

    public Instant getDecidedAt() {
        return decidedAt;
    }

    public UUID getDecidedBy() {
        return decidedBy;
    }
}
