package com.factoryflow.order.controller;

import com.factoryflow.order.dto.EstimateOrderRequest;
import com.factoryflow.order.dto.OrderResponse;
import com.factoryflow.order.dto.PlaceOrderRequest;
import com.factoryflow.order.service.OrderService;
import com.factoryflow.scheduling.dto.LeadTimeEstimateResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import com.factoryflow.security.SecurityRoles;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/estimate")
    @PreAuthorize(SecurityRoles.IS_BUYER)
    public LeadTimeEstimateResponse estimate(
            @Valid @RequestBody EstimateOrderRequest request,
            Authentication authentication
    ) {
        return orderService.estimate(request, authentication.getName());
    }

    @PostMapping
    @PreAuthorize(SecurityRoles.IS_BUYER)
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse placeOrder(
            @Valid @RequestBody PlaceOrderRequest request,
            Authentication authentication
    ) {
        return orderService.placeOrder(request, authentication.getName());
    }

    @GetMapping("/{orderId}")
    @PreAuthorize("isAuthenticated()")
    public OrderResponse getOrder(
            @PathVariable UUID orderId,
            Authentication authentication
    ) {
        return orderService.getOrder(orderId, authentication.getName());
    }

    @GetMapping("/my")
    @PreAuthorize(SecurityRoles.IS_BUYER)
    public Page<OrderResponse> myOrders(Authentication authentication, Pageable pageable) {
        return orderService.listMyOrders(authentication.getName(), pageable);
    }

    @PostMapping("/{orderId}/cancel")
    @PreAuthorize(SecurityRoles.IS_BUYER)
    public OrderResponse cancel(
            @PathVariable UUID orderId,
            Authentication authentication
    ) {
        return orderService.cancelOrder(orderId, authentication.getName());
    }
}
