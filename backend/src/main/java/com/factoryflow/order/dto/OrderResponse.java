package com.factoryflow.order.dto;

import com.factoryflow.order.entity.OrderStatus;
import com.factoryflow.order.entity.OrderType;
import com.factoryflow.order.entity.PaymentMethod;
import com.factoryflow.scheduling.dto.LeadTimeEstimateResponse;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        String orderNumber,
        OrderStatus status,
        OrderType orderType,
        PaymentMethod paymentMethod,
        String currency,
        long subtotalAmountMinor,
        long feeAmountMinor,
        long discountAmountMinor,
        long taxAmountMinor,
        long totalAmountMinor,
        String baseCurrency,
        long baseTotalAmountMinor,
        Instant placedAt,
        List<OrderItemResponse> items,
        LeadTimeEstimateResponse leadTimeEstimate
) {
}
