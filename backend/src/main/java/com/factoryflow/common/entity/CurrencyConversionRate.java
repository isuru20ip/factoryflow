package com.factoryflow.common.entity;

import com.factoryflow.common.domain.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "currency_conversion_rates")
public class CurrencyConversionRate extends BaseAuditableEntity {

    @org.hibernate.annotations.JdbcTypeCode(java.sql.Types.CHAR)
    @Column(name = "from_currency", nullable = false, length = 3)
    private String fromCurrency;

    @org.hibernate.annotations.JdbcTypeCode(java.sql.Types.CHAR)
    @Column(name = "to_currency", nullable = false, length = 3)
    private String toCurrency;

    @Column(name = "rate_micros", nullable = false)
    private long rateMicros;

    @Column(name = "effective_at", nullable = false)
    private Instant effectiveAt;

    @Column(nullable = false)
    private boolean active;

    protected CurrencyConversionRate() {
        super();
    }

    private CurrencyConversionRate(
            UUID id,
            String fromCurrency,
            String toCurrency,
            long rateMicros,
            Instant effectiveAt
    ) {
        super(id);
        this.fromCurrency = fromCurrency;
        this.toCurrency = toCurrency;
        this.rateMicros = rateMicros;
        this.effectiveAt = effectiveAt;
        this.active = true;
    }

    public static CurrencyConversionRate create(
            String fromCurrency,
            String toCurrency,
            long rateMicros,
            Instant effectiveAt
    ) {
        if (rateMicros <= 0) {
            throw new IllegalArgumentException("Conversion rate must be positive.");
        }

        return new CurrencyConversionRate(
                UUID.randomUUID(),
                fromCurrency,
                toCurrency,
                rateMicros,
                effectiveAt
        );
    }

    public String getFromCurrency() {
        return fromCurrency;
    }

    public String getToCurrency() {
        return toCurrency;
    }

    public long getRateMicros() {
        return rateMicros;
    }

    public Instant getEffectiveAt() {
        return effectiveAt;
    }

    public boolean isActive() {
        return active;
    }
}
