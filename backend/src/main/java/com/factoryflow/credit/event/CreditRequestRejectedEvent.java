package com.factoryflow.credit.event;

import java.util.UUID;

/**
 * Published after a credit request is rejected and committed.
 * Consumed by {@link CreditEventListener} to release inventory in a new transaction.
 */
public record CreditRequestRejectedEvent(UUID orderId, UUID managerId) {}
