package com.factoryflow.credit.event;

import java.util.UUID;

/**
 * Published after a credit request is approved and committed.
 * Consumed by {@link CreditEventListener} to schedule production in a new transaction.
 */
public record CreditRequestApprovedEvent(UUID orderId, UUID managerId) {}
