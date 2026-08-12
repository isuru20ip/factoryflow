package com.factoryflow.scheduling.dto;

import java.time.LocalDate;

public record LeadTimeEstimateResponse(
        int totalUnits,
        long backlogUnits,
        int dailyCapacityUnits,
        long priorityMultiplierBasisPoints,
        int leadTimeDays,
        LocalDate estimatedStartDate,
        LocalDate estimatedCompletionDate
) {
}
