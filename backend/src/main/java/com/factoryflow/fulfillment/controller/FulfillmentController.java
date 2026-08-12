package com.factoryflow.fulfillment.controller;

import com.factoryflow.fulfillment.dto.DispatchOrderRequest;
import com.factoryflow.fulfillment.dto.DeliverOrderRequest;
import com.factoryflow.fulfillment.dto.FulfillmentOrderResponse;
import com.factoryflow.fulfillment.dto.FulfillmentQueueItem;
import com.factoryflow.fulfillment.service.FulfillmentService;
import com.factoryflow.order.entity.OrderStatus;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/fulfillment/orders")
public class FulfillmentController {

    private final FulfillmentService fulfillmentService;

    public FulfillmentController(FulfillmentService fulfillmentService) {
        this.fulfillmentService = fulfillmentService;
    }

    @PostMapping("/{orderId}/pack")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'OWNER')")
    public FulfillmentOrderResponse pack(
            @PathVariable UUID orderId,
            Authentication authentication
    ) {
        return fulfillmentService.pack(orderId, authentication.getName());
    }

    @PostMapping("/{orderId}/dispatch")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'OWNER')")
    public FulfillmentOrderResponse dispatch(
            @PathVariable UUID orderId,
            @Valid @RequestBody DispatchOrderRequest request,
            Authentication authentication
    ) {
        return fulfillmentService.dispatch(orderId, request, authentication.getName());
    }

    @PostMapping("/{orderId}/in-transit")
    @PreAuthorize("hasAnyRole('DELIVERY', 'OWNER')")
    public FulfillmentOrderResponse markInTransit(
            @PathVariable UUID orderId,
            Authentication authentication
    ) {
        return fulfillmentService.markInTransit(orderId, authentication.getName());
    }

    @PostMapping("/{orderId}/deliver")
    @PreAuthorize("hasAnyRole('DELIVERY', 'OWNER')")
    public FulfillmentOrderResponse deliver(
            @PathVariable UUID orderId,
            @Valid @RequestBody DeliverOrderRequest request,
            Authentication authentication
    ) {
        return fulfillmentService.deliver(orderId, request, authentication.getName());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'DELIVERY', 'MANAGER', 'OWNER')")
    public List<FulfillmentQueueItem> queue(@RequestParam OrderStatus status) {
        return fulfillmentService.getQueue(status);
    }

    @GetMapping("/{orderId}")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'DELIVERY', 'MANAGER', 'OWNER')")
    public FulfillmentOrderResponse get(
            @PathVariable UUID orderId,
            Authentication authentication
    ) {
        return fulfillmentService.getOrder(orderId, authentication.getName());
    }
}
