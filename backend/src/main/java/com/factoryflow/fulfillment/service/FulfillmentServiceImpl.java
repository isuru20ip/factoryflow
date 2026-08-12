package com.factoryflow.fulfillment.service;

import com.factoryflow.catalog.repository.InventoryRepository;
import com.factoryflow.exception.ResourceNotFoundException;
import com.factoryflow.fulfillment.dto.DispatchOrderRequest;
import com.factoryflow.fulfillment.dto.DeliverOrderRequest;
import com.factoryflow.fulfillment.dto.FulfillmentOrderResponse;
import com.factoryflow.fulfillment.dto.FulfillmentQueueItem;
import com.factoryflow.fulfillment.entity.Shipment;
import com.factoryflow.fulfillment.repository.ShipmentRepository;
import com.factoryflow.identity.entity.User;
import com.factoryflow.identity.service.UserLoader;
import com.factoryflow.order.dto.OrderItemResponse;
import com.factoryflow.order.entity.Order;
import com.factoryflow.order.entity.OrderStatus;
import com.factoryflow.order.entity.OrderStatusHistory;
import com.factoryflow.order.repository.OrderRepository;
import com.factoryflow.order.repository.OrderStatusHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class FulfillmentServiceImpl implements FulfillmentService {

    private final UserLoader userLoader;
    private final OrderRepository orderRepository;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;
    private final ShipmentRepository shipmentRepository;
    private final InventoryRepository inventoryRepository;

    public FulfillmentServiceImpl(
            UserLoader userLoader,
            OrderRepository orderRepository,
            OrderStatusHistoryRepository orderStatusHistoryRepository,
            ShipmentRepository shipmentRepository,
            InventoryRepository inventoryRepository
    ) {
        this.userLoader = userLoader;
        this.orderRepository = orderRepository;
        this.orderStatusHistoryRepository = orderStatusHistoryRepository;
        this.shipmentRepository = shipmentRepository;
        this.inventoryRepository = inventoryRepository;
    }

    @Override
    public FulfillmentOrderResponse markReadyForPicking(UUID orderId, String username) {
        User user = userLoader.getActiveUser(username);
        Order order = loadOrder(orderId);

        transition(order, OrderStatus.READY_FOR_PICKING, user.getId(), "Production completed; ready for picking.");

        Shipment shipment = shipmentRepository.findByOrderId(orderId)
                .orElseGet(() -> shipmentRepository.save(Shipment.create(orderId)));

        return toResponse(order, shipment);
    }

    @Override
    public FulfillmentOrderResponse pack(UUID orderId, String username) {
        User user = userLoader.getActiveUser(username);
        Order order = loadOrder(orderId);

        transition(order, OrderStatus.PACKED, user.getId(), "Order packed by warehouse.");

        Shipment shipment = shipmentRepository.findByOrderId(orderId).orElse(null);

        return toResponse(order, shipment);
    }

    @Override
    public FulfillmentOrderResponse dispatch(UUID orderId, DispatchOrderRequest request, String username) {
        User user = userLoader.getActiveUser(username);
        Order order = loadOrder(orderId);

        Shipment shipment = shipmentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found for order."));

        transition(order, OrderStatus.DISPATCHED_TO_COURIER, user.getId(), "Order dispatched to courier.");

        shipment.dispatch(request.courier(), request.trackingNumber());
        shipmentRepository.save(shipment);

        consumeReservedInventory(order);

        return toResponse(order, shipment);
    }

    @Override
    public FulfillmentOrderResponse markInTransit(UUID orderId, String username) {
        User user = userLoader.getActiveUser(username);
        Order order = loadOrder(orderId);

        Shipment shipment = shipmentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found for order."));

        transition(order, OrderStatus.IN_TRANSIT, user.getId(), "Order is in transit.");

        shipment.markInTransit();
        shipmentRepository.save(shipment);

        return toResponse(order, shipment);
    }

    @Override
    public FulfillmentOrderResponse deliver(UUID orderId, DeliverOrderRequest request, String username) {
        User user = userLoader.getActiveUser(username);
        Order order = loadOrder(orderId);

        Shipment shipment = shipmentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found for order."));

        transition(order, OrderStatus.DELIVERED, user.getId(), "Order delivered.");

        shipment.deliver(request.proofOfDeliveryUrl());
        shipmentRepository.save(shipment);

        return toResponse(order, shipment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FulfillmentQueueItem> getQueue(OrderStatus status) {
        List<Order> orders = orderRepository.findByStatus(status);

        return orders.stream()
                .map(order -> {
                    Shipment shipment = shipmentRepository.findByOrderId(order.getId()).orElse(null);

                    return new FulfillmentQueueItem(
                            order.getId(),
                            order.getOrderNumber(),
                            order.getStatus(),
                            shipment == null ? null : shipment.getStatus(),
                            order.getTotalUnits(),
                            order.getPlacedAt()
                    );
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public FulfillmentOrderResponse getOrder(UUID orderId, String username) {
        userLoader.getActiveUser(username);

        Order order = loadOrder(orderId);
        Shipment shipment = shipmentRepository.findByOrderId(orderId).orElse(null);

        return toResponse(order, shipment);
    }

    private Order loadOrder(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));
    }

    private void transition(Order order, OrderStatus target, UUID actorId, String reason) {
        OrderStatus from = order.getStatus();

        order.transitionTo(target);
        orderRepository.save(order);

        orderStatusHistoryRepository.save(
                OrderStatusHistory.create(order.getId(), from, target, actorId, reason)
        );
    }

    private void consumeReservedInventory(Order order) {
        order.getItems().forEach(item ->
                inventoryRepository.findByProduct_Id(item.getProductId())
                        .ifPresent(inventory -> {
                            inventory.consumeReserved(item.getQuantity());
                            inventoryRepository.save(inventory);
                        })
        );
    }

    private FulfillmentOrderResponse toResponse(Order order, Shipment shipment) {
        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getProductId(),
                        item.getProductSku(),
                        item.getProductName(),
                        item.getQuantity(),
                        item.getUnitPriceMinor(),
                        item.getCurrency(),
                        item.getLineTotalMinor()
                ))
                .toList();

        return new FulfillmentOrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getStatus(),
                order.getBuyerId(),
                order.getCurrency(),
                order.getTotalAmountMinor(),
                order.getPlacedAt(),
                shipment == null ? null : shipment.getId(),
                shipment == null ? null : shipment.getStatus(),
                shipment == null ? null : shipment.getCourier(),
                shipment == null ? null : shipment.getTrackingNumber(),
                shipment == null ? null : shipment.getDispatchedAt(),
                shipment == null ? null : shipment.getDeliveredAt(),
                items
        );
    }
}
