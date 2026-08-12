package com.factoryflow.fulfillment.dto;

import com.factoryflow.fulfillment.entity.ShipmentStatus;
import com.factoryflow.order.dto.OrderItemResponse;
import com.factoryflow.order.entity.OrderStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record FulfillmentOrderResponse(
        UUID orderId,
        String orderNumber,
        OrderStatus orderStatus,
        UUID buyerId,
        String currency,
        long totalAmountMinor,
        Instant placedAt,
        UUID shipmentId,
        ShipmentStatus shipmentStatus,
        String courier,
        String trackingNumber,
        Instant dispatchedAt,
        Instant deliveredAt,
        List<OrderItemResponse> items
) {
}
