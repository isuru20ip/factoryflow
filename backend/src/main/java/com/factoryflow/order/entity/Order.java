package com.factoryflow.order.entity;

import com.factoryflow.common.domain.BaseAuditableEntity;
import com.factoryflow.exception.BadRequestException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import com.factoryflow.order.statemachine.OrderStateMachine;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class Order extends BaseAuditableEntity {

    @Column(name = "order_number", nullable = false, unique = true, length = 50)
    private String orderNumber;

    @Column(name = "buyer_id", nullable = false)
    private UUID buyerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private OrderStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_type", nullable = false, length = 50)
    private OrderType orderType;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 50)
    private PaymentMethod paymentMethod;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "base_currency", nullable = false, length = 3)
    private String baseCurrency;

    @Column(name = "subtotal_amount_minor", nullable = false)
    private long subtotalAmountMinor;

    @Column(name = "fee_amount_minor", nullable = false)
    private long feeAmountMinor;

    @Column(name = "discount_amount_minor", nullable = false)
    private long discountAmountMinor;

    @Column(name = "tax_amount_minor", nullable = false)
    private long taxAmountMinor;

    @Column(name = "total_amount_minor", nullable = false)
    private long totalAmountMinor;

    @Column(name = "base_total_amount_minor", nullable = false)
    private long baseTotalAmountMinor;

    @Column(name = "placed_at", nullable = false)
    private Instant placedAt;

    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<OrderItem> items = new ArrayList<>();

    protected Order() {
        super();
    }

    private Order(
            UUID id,
            String orderNumber,
            UUID buyerId,
            OrderType orderType,
            PaymentMethod paymentMethod,
            String currency,
            String baseCurrency,
            long subtotalAmountMinor,
            long feeAmountMinor,
            long discountAmountMinor,
            long taxAmountMinor,
            long totalAmountMinor,
            long baseTotalAmountMinor
    ) {
        super(id);
        this.orderNumber = orderNumber;
        this.buyerId = buyerId;
        this.status = OrderStatus.ORDER_PLACED;
        this.orderType = orderType;
        this.paymentMethod = paymentMethod;
        this.currency = currency;
        this.baseCurrency = baseCurrency;
        this.subtotalAmountMinor = subtotalAmountMinor;
        this.feeAmountMinor = feeAmountMinor;
        this.discountAmountMinor = discountAmountMinor;
        this.taxAmountMinor = taxAmountMinor;
        this.totalAmountMinor = totalAmountMinor;
        this.baseTotalAmountMinor = baseTotalAmountMinor;
        this.placedAt = Instant.now();
    }

    public static Order create(
            String orderNumber,
            UUID buyerId,
            OrderType orderType,
            PaymentMethod paymentMethod,
            String currency,
            String baseCurrency,
            long subtotalAmountMinor,
            long feeAmountMinor,
            long discountAmountMinor,
            long taxAmountMinor,
            long totalAmountMinor,
            long baseTotalAmountMinor
    ) {
        if (subtotalAmountMinor < 0) {
            throw new BadRequestException("Subtotal amount must be non-negative.");
        }

        if (feeAmountMinor < 0) {
            throw new BadRequestException("Fee amount must be non-negative.");
        }

        if (discountAmountMinor < 0) {
            throw new BadRequestException("Discount amount must be non-negative.");
        }

        if (taxAmountMinor < 0) {
            throw new BadRequestException("Tax amount must be non-negative.");
        }

        if (totalAmountMinor < 0) {
            throw new BadRequestException("Total amount must be non-negative.");
        }

        if (baseTotalAmountMinor < 0) {
            throw new BadRequestException("Base total amount must be non-negative.");
        }

        return new Order(
                UUID.randomUUID(),
                orderNumber,
                buyerId,
                orderType,
                paymentMethod,
                currency,
                baseCurrency,
                subtotalAmountMinor,
                feeAmountMinor,
                discountAmountMinor,
                taxAmountMinor,
                totalAmountMinor,
                baseTotalAmountMinor
        );
    }

    public void addItem(OrderItem item) {
        items.add(item);
        item.assignOrder(this);
    }

    public void transitionTo(OrderStatus newStatus) {
        OrderStateMachine.validateTransition(this.status, newStatus);
        this.status = newStatus;
    }

    public int getTotalUnits() {
        return items.stream()
                .mapToInt(OrderItem::getQuantity)
                .sum();
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public UUID getBuyerId() {
        return buyerId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public OrderType getOrderType() {
        return orderType;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public String getCurrency() {
        return currency;
    }

    public String getBaseCurrency() {
        return baseCurrency;
    }

    public long getSubtotalAmountMinor() {
        return subtotalAmountMinor;
    }

    public long getFeeAmountMinor() {
        return feeAmountMinor;
    }

    public long getDiscountAmountMinor() {
        return discountAmountMinor;
    }

    public long getTaxAmountMinor() {
        return taxAmountMinor;
    }

    public long getTotalAmountMinor() {
        return totalAmountMinor;
    }

    public long getBaseTotalAmountMinor() {
        return baseTotalAmountMinor;
    }

    public Instant getPlacedAt() {
        return placedAt;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}
