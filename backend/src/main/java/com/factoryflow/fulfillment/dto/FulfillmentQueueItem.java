package com.factoryflow.fulfillment.dto;

import com.factoryflow.fulfillment.entity.ShipmentStatus;
import com.factoryflow.order.entity.OrderStatus;

import java.time.Instant;
import java.util.UUID;

public record FulfillmentQueueItem(
        UUID orderId,
        String orderNumber,
        OrderStatus orderStatus,
        ShipmentStatus shipmentStatus,
        int totalUnits,
        Instant placedAt
) {
}
