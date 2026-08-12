package com.factoryflow.order.statemachine;

import com.factoryflow.exception.InvalidOrderTransitionException;
import com.factoryflow.order.entity.OrderStatus;

import java.util.Map;
import java.util.Set;

public final class OrderStateMachine {

    private static final Map<OrderStatus, Set<OrderStatus>> VALID_TRANSITIONS = Map.of(
            OrderStatus.ORDER_PLACED,
            Set.of(OrderStatus.CREDIT_PENDING, OrderStatus.QUEUED_IN_PRODUCTION, OrderStatus.CANCELLED),

            OrderStatus.CREDIT_PENDING,
            Set.of(OrderStatus.QUEUED_IN_PRODUCTION, OrderStatus.CANCELLED),

            OrderStatus.QUEUED_IN_PRODUCTION,
            Set.of(OrderStatus.READY_FOR_PICKING, OrderStatus.CANCELLED),

            OrderStatus.READY_FOR_PICKING,
            Set.of(OrderStatus.PACKED, OrderStatus.CANCELLED),

            OrderStatus.PACKED,
            Set.of(OrderStatus.DISPATCHED_TO_COURIER),

            OrderStatus.DISPATCHED_TO_COURIER,
            Set.of(OrderStatus.IN_TRANSIT),

            OrderStatus.IN_TRANSIT,
            Set.of(OrderStatus.DELIVERED),

            OrderStatus.DELIVERED,
            Set.of(),

            OrderStatus.CANCELLED,
            Set.of()
    );

    private OrderStateMachine() {
    }

    public static void validateTransition(OrderStatus from, OrderStatus to) {
        if (from == null || to == null) {
            throw new InvalidOrderTransitionException("Order status is required for transition.");
        }

        Set<OrderStatus> allowed = VALID_TRANSITIONS.getOrDefault(from, Set.of());

        if (!allowed.contains(to)) {
            throw new InvalidOrderTransitionException(
                    "Cannot transition order from " + from + " to " + to + "."
            );
        }
    }

    public static boolean canTransition(OrderStatus from, OrderStatus to) {
        if (from == null || to == null) {
            return false;
        }

        return VALID_TRANSITIONS.getOrDefault(from, Set.of()).contains(to);
    }
}
