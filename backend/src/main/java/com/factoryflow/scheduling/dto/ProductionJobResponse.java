package com.factoryflow.scheduling.dto;

import com.factoryflow.scheduling.entity.ProductionJobStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ProductionJobResponse(
        UUID id,
        UUID orderId,
        ProductionJobStatus status,
        int priority,
        int totalUnits,
        LocalDate estimatedStartDate,
        LocalDate estimatedCompletionDate,
        Instant actualStartedAt,
        Instant actualCompletedAt
) {
}
