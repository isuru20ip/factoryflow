package com.factoryflow.credit.entity;

import com.factoryflow.common.domain.BaseAuditableEntity;
import com.factoryflow.exception.BadRequestException;
import com.factoryflow.exception.InsufficientCreditException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "credit_lines")
public class CreditLine extends BaseAuditableEntity {

    @Column(name = "buyer_id", nullable = false)
    private UUID buyerId;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "credit_limit_minor", nullable = false)
    private long creditLimitMinor;

    @Column(name = "credit_used_minor", nullable = false)
    private long creditUsedMinor;

    @Column(nullable = false)
    private boolean active;

    protected CreditLine() {
        super();
    }

    private CreditLine(
            UUID id,
            UUID buyerId,
            String currency,
            long creditLimitMinor
    ) {
        super(id);
        this.buyerId = buyerId;
        this.currency = currency;
        this.creditLimitMinor = creditLimitMinor;
        this.creditUsedMinor = 0L;
        this.active = true;
    }

    public static CreditLine create(
            UUID buyerId,
            String currency,
            long creditLimitMinor
    ) {
        if (creditLimitMinor < 0) {
            throw new BadRequestException("Credit limit must be non-negative.");
        }

        return new CreditLine(UUID.randomUUID(), buyerId, currency, creditLimitMinor);
    }

    public void activate() {
        this.active = true;
    }

    public void increaseLimit(long amountMinor) {
        if (amountMinor <= 0) {
            throw new BadRequestException("Credit limit increase must be positive.");
        }

        this.creditLimitMinor += amountMinor;
        this.active = true;
    }

    public void reserve(long amountMinor) {
        if (amountMinor <= 0) {
            throw new BadRequestException("Credit reservation amount must be positive.");
        }

        if (!active) {
            throw new InsufficientCreditException("Credit line is inactive.");
        }

        if (creditUsedMinor + amountMinor > creditLimitMinor) {
            throw new InsufficientCreditException("Insufficient available credit.");
        }

        this.creditUsedMinor += amountMinor;
    }

    public void forceReserve(long amountMinor) {
        if (amountMinor <= 0) {
            throw new BadRequestException("Credit reservation amount must be positive.");
        }

        if (!active) {
            throw new InsufficientCreditException("Credit line is inactive.");
        }

        this.creditUsedMinor += amountMinor;
    }

    public void release(long amountMinor) {
        if (amountMinor <= 0) {
            throw new BadRequestException("Credit release amount must be positive.");
        }

        this.creditUsedMinor = Math.max(0L, this.creditUsedMinor - amountMinor);
    }

    public long getAvailableCreditMinor() {
        return Math.max(0L, creditLimitMinor - creditUsedMinor);
    }

    public UUID getBuyerId() {
        return buyerId;
    }

    public String getCurrency() {
        return currency;
    }

    public long getCreditLimitMinor() {
        return creditLimitMinor;
    }

    public long getCreditUsedMinor() {
        return creditUsedMinor;
    }

    public boolean isActive() {
        return active;
    }
}
