package com.factoryflow.catalog.entity;

import com.factoryflow.common.domain.BaseAuditableEntity;
import com.factoryflow.exception.BadRequestException;
import com.factoryflow.exception.ConflictException;
import com.factoryflow.exception.InsufficientInventoryException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "inventory")
public class Inventory extends BaseAuditableEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "product_id",
            nullable = false,
            unique = true,
            foreignKey = @ForeignKey(name = "fk_inventory_product")
    )
    private Product product;

    @Column(name = "available_quantity", nullable = false)
    private int availableQuantity;

    @Column(name = "reserved_quantity", nullable = false)
    private int reservedQuantity;

    protected Inventory() {
        super();
    }

    private Inventory(UUID id, Product product, int availableQuantity) {
        super(id);
        this.product = product;
        this.availableQuantity = availableQuantity;
        this.reservedQuantity = 0;
    }

    public static Inventory create(Product product, int availableQuantity) {
        if (availableQuantity < 0) {
            throw new BadRequestException("Available quantity must be non-negative.");
        }

        return new Inventory(UUID.randomUUID(), product, availableQuantity);
    }

    public void reserve(int quantity) {
        if (quantity <= 0) {
            throw new BadRequestException("Reservation quantity must be positive.");
        }

        if (availableQuantity < quantity) {
            throw new InsufficientInventoryException(
                    "Insufficient inventory for product " + product.getSku() + "."
            );
        }

        this.availableQuantity -= quantity;
        this.reservedQuantity += quantity;
    }

    public void release(int quantity) {
        if (quantity <= 0) {
            throw new BadRequestException("Release quantity must be positive.");
        }

        if (reservedQuantity < quantity) {
            throw new ConflictException("Cannot release more inventory than is reserved.");
        }

        this.reservedQuantity -= quantity;
        this.availableQuantity += quantity;
    }

    public void consumeReserved(int quantity) {
        if (quantity <= 0) {
            throw new BadRequestException("Consumption quantity must be positive.");
        }

        if (reservedQuantity < quantity) {
            throw new ConflictException("Cannot consume more reserved inventory than is reserved.");
        }

        this.reservedQuantity -= quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public int getReservedQuantity() {
        return reservedQuantity;
    }
}
