package com.factoryflow.scheduling.entity;

import com.factoryflow.common.domain.BaseAuditableEntity;
import com.factoryflow.exception.BadRequestException;
import com.factoryflow.exception.ConflictException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "production_jobs")
public class ProductionJob extends BaseAuditableEntity {

    @Column(name = "order_id", nullable = false, unique = true)
    private UUID orderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ProductionJobStatus status;

    @Column(nullable = false)
    private int priority;

    @Column(name = "total_units", nullable = false)
    private int totalUnits;

    @Column(name = "estimated_start_date")
    private LocalDate estimatedStartDate;

    @Column(name = "estimated_completion_date")
    private LocalDate estimatedCompletionDate;

    @Column(name = "actual_started_at")
    private Instant actualStartedAt;

    @Column(name = "actual_completed_at")
    private Instant actualCompletedAt;

    protected ProductionJob() {
        super();
    }

    private ProductionJob(
            UUID id,
            UUID orderId,
            int priority,
            int totalUnits
    ) {
        super(id);
        this.orderId = orderId;
        this.status = ProductionJobStatus.QUEUED;
        this.priority = priority;
        this.totalUnits = totalUnits;
    }

    public static ProductionJob create(
            UUID orderId,
            int priority,
            int totalUnits
    ) {
        if (priority <= 0) {
            throw new BadRequestException("Priority must be positive.");
        }

        if (totalUnits <= 0) {
            throw new BadRequestException("Total production units must be positive.");
        }

        return new ProductionJob(UUID.randomUUID(), orderId, priority, totalUnits);
    }

    public void schedule(LocalDate estimatedStartDate, LocalDate estimatedCompletionDate) {
        this.estimatedStartDate = estimatedStartDate;
        this.estimatedCompletionDate = estimatedCompletionDate;
    }

    public void start() {
        if (status != ProductionJobStatus.QUEUED) {
            throw new ConflictException("Only queued production jobs can be started.");
        }

        this.status = ProductionJobStatus.IN_PROGRESS;
        this.actualStartedAt = Instant.now();
    }

    public void complete() {
        if (status != ProductionJobStatus.IN_PROGRESS) {
            throw new ConflictException("Only in-progress production jobs can be completed.");
        }

        this.status = ProductionJobStatus.COMPLETED;
        this.actualCompletedAt = Instant.now();
    }

    public void cancel() {
        if (status == ProductionJobStatus.COMPLETED) {
            throw new ConflictException("Completed production jobs cannot be cancelled.");
        }

        this.status = ProductionJobStatus.CANCELLED;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public ProductionJobStatus getStatus() {
        return status;
    }

    public int getPriority() {
        return priority;
    }

    public int getTotalUnits() {
        return totalUnits;
    }

    public LocalDate getEstimatedStartDate() {
        return estimatedStartDate;
    }

    public LocalDate getEstimatedCompletionDate() {
        return estimatedCompletionDate;
    }

    public Instant getActualStartedAt() {
        return actualStartedAt;
    }

    public Instant getActualCompletedAt() {
        return actualCompletedAt;
    }
}
