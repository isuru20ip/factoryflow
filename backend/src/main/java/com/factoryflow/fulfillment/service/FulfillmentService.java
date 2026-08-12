package com.factoryflow.fulfillment.service;

import com.factoryflow.fulfillment.dto.DispatchOrderRequest;
import com.factoryflow.fulfillment.dto.DeliverOrderRequest;
import com.factoryflow.fulfillment.dto.FulfillmentOrderResponse;
import com.factoryflow.fulfillment.dto.FulfillmentQueueItem;
import com.factoryflow.order.entity.OrderStatus;

import java.util.List;
import java.util.UUID;

public interface FulfillmentService {

    FulfillmentOrderResponse markReadyForPicking(UUID orderId, String username);

    FulfillmentOrderResponse pack(UUID orderId, String username);

    FulfillmentOrderResponse dispatch(UUID orderId, DispatchOrderRequest request, String username);

    FulfillmentOrderResponse markInTransit(UUID orderId, String username);

    FulfillmentOrderResponse deliver(UUID orderId, DeliverOrderRequest request, String username);

    List<FulfillmentQueueItem> getQueue(OrderStatus status);

    FulfillmentOrderResponse getOrder(UUID orderId, String username);
}
