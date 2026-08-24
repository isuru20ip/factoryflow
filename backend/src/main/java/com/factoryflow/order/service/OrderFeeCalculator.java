package com.factoryflow.order.service;

import com.factoryflow.order.entity.OrderType;
import org.springframework.stereotype.Component;

/**
 * Pure fee calculation logic. No I/O or side effects.
 * Extracted from {@link OrderServiceImpl} to apply Single Responsibility.
 */
@Component
public class OrderFeeCalculator {

    private static final long BASIS_POINTS_DENOMINATOR = 10_000L;
    private static final long BASIS_POINTS_ROUNDING    = BASIS_POINTS_DENOMINATOR / 2;

    /**
     * Calculates the surcharge fee for an order.
     *
     * @param orderType         the type of order (STANDARD, FAST_TRACK)
     * @param subtotal          the order subtotal in minor currency units
     * @param feeBasisPoints    the fee rate in basis points (e.g. 500 = 5.00%)
     * @return the fee in minor currency units, rounded half-up
     */
    public long calculateFee(OrderType orderType, long subtotal, long feeBasisPoints) {
        if (orderType != OrderType.FAST_TRACK) {
            return 0L;
        }
        return (subtotal * feeBasisPoints + BASIS_POINTS_ROUNDING) / BASIS_POINTS_DENOMINATOR;
    }
}
