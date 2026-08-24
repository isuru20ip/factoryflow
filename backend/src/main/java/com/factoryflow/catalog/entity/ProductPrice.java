package com.factoryflow.catalog.entity;

import com.factoryflow.common.domain.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.UUID;

@Entity
@Table(
        name = "product_prices",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_product_prices_product_currency",
                        columnNames = {"product_id", "currency"}
                )
        }
)
public class ProductPrice extends BaseAuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "product_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_product_prices_product")
    )
    private Product product;

    @org.hibernate.annotations.JdbcTypeCode(java.sql.Types.CHAR)
    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "unit_price_minor", nullable = false)
    private long unitPriceMinor;

    @Column(nullable = false)
    private boolean active;

    protected ProductPrice() {
        super();
    }

    private ProductPrice(
            UUID id,
            Product product,
            String currency,
            long unitPriceMinor
    ) {
        super(id);
        this.product = product;
        this.currency = currency;
        this.unitPriceMinor = unitPriceMinor;
        this.active = true;
    }

    public static ProductPrice create(
            Product product,
            String currency,
            long unitPriceMinor
    ) {
        if (unitPriceMinor < 0) {
            throw new IllegalArgumentException("Unit price must be non-negative.");
        }

        return new ProductPrice(UUID.randomUUID(), product, currency, unitPriceMinor);
    }

    public Product getProduct() {
        return product;
    }

    public String getCurrency() {
        return currency;
    }

    public long getUnitPriceMinor() {
        return unitPriceMinor;
    }

    public void setUnitPriceMinor(long unitPriceMinor) {
        if (unitPriceMinor < 0) {
            throw new IllegalArgumentException("Unit price must be non-negative.");
        }
        this.unitPriceMinor = unitPriceMinor;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
