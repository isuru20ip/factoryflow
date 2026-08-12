package com.factoryflow.order.dto;

import java.util.UUID;

public record OrderItemResponse(
        UUID productId,
        String productSku,
        String productName,
        int quantity,
        long unitPriceMinor,
        String currency,
        long lineTotalMinor
) {
}
