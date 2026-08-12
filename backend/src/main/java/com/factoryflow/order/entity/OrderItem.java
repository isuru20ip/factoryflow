package com.factoryflow.order.entity;

import com.factoryflow.common.domain.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "order_items")
public class OrderItem extends BaseAuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "order_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_order_items_order")
    )
    private Order order;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "product_sku", nullable = false, length = 100)
    private String productSku;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "unit_price_minor", nullable = false)
    private long unitPriceMinor;

    @org.hibernate.annotations.JdbcTypeCode(java.sql.Types.CHAR)
    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "line_total_minor", nullable = false)
    private long lineTotalMinor;

    protected OrderItem() {
        super();
    }

    private OrderItem(
            UUID id,
            UUID productId,
            String productSku,
            String productName,
            int quantity,
            long unitPriceMinor,
            String currency
    ) {
        super(id);
        this.productId = productId;
        this.productSku = productSku;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPriceMinor = unitPriceMinor;
        this.currency = currency;
        this.lineTotalMinor = unitPriceMinor * quantity;
    }

    public static OrderItem create(
            UUID productId,
            String productSku,
            String productName,
            int quantity,
            long unitPriceMinor,
            String currency
    ) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Order item quantity must be greater than zero.");
        }

        if (unitPriceMinor < 0) {
            throw new IllegalArgumentException("Unit price must be non-negative.");
        }

        return new OrderItem(
                UUID.randomUUID(),
                productId,
                productSku,
                productName,
                quantity,
                unitPriceMinor,
                currency
        );
    }

    void assignOrder(Order order) {
        this.order = order;
    }

    public Order getOrder() {
        return order;
    }

    public UUID getProductId() {
        return productId;
    }

    public String getProductSku() {
        return productSku;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public long getUnitPriceMinor() {
        return unitPriceMinor;
    }

    public String getCurrency() {
        return currency;
    }

    public long getLineTotalMinor() {
        return lineTotalMinor;
    }
}
