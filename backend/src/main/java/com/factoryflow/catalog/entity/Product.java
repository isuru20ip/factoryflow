package com.factoryflow.catalog.entity;

import com.factoryflow.common.domain.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "products")
public class Product extends BaseAuditableEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String sku;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private boolean active;

    protected Product() {
        super();
    }

    private Product(UUID id, String sku, String name, String description) {
        super(id);
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.active = true;
    }

    public static Product create(String sku, String name, String description) {
        return new Product(UUID.randomUUID(), sku, name, description);
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isActive() {
        return active;
    }
}
