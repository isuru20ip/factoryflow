package com.factoryflow.scheduling.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "production_capacity")
public class ProductionCapacity {

    @Id
    @Column(name = "capacity_date", nullable = false)
    private LocalDate capacityDate;

    @Column(name = "capacity_units", nullable = false)
    private int capacityUnits;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    protected ProductionCapacity() {
    }

    private ProductionCapacity(LocalDate capacityDate, int capacityUnits) {
        this.capacityDate = capacityDate;
        this.capacityUnits = capacityUnits;
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
        this.version = 0L;
    }

    public static ProductionCapacity create(LocalDate capacityDate, int capacityUnits) {
        if (capacityUnits < 0) {
            throw new IllegalArgumentException("Capacity units must be non-negative.");
        }

        return new ProductionCapacity(capacityDate, capacityUnits);
    }

    @PreUpdate
    public void touch() {
        this.updatedAt = Instant.now();
    }

    public LocalDate getCapacityDate() {
        return capacityDate;
    }

    public int getCapacityUnits() {
        return capacityUnits;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Long getVersion() {
        return version;
    }
}
