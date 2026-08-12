package com.factoryflow.credit.dto;

import com.factoryflow.credit.entity.CreditRequestStatus;

import java.time.Instant;
import java.util.UUID;

public record CreditRequestResponse(
        UUID id,
        UUID buyerId,
        UUID orderId,
        long requestedAmountMinor,
        String currency,
        CreditRequestStatus status,
        String reason,
        Instant requestedAt,
        Instant decidedAt,
        UUID decidedBy
) {
}
