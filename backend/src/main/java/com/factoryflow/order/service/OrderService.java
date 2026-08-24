package com.factoryflow.order.service;

import com.factoryflow.order.dto.EstimateOrderRequest;
import com.factoryflow.order.dto.OrderResponse;
import com.factoryflow.order.dto.PlaceOrderRequest;
import com.factoryflow.scheduling.dto.LeadTimeEstimateResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface OrderService {

    LeadTimeEstimateResponse estimate(EstimateOrderRequest request, String username);

    OrderResponse placeOrder(PlaceOrderRequest request, String username);

    OrderResponse getOrder(UUID orderId, String username);

    Page<OrderResponse> listMyOrders(String username, Pageable pageable);

    OrderResponse cancelOrder(UUID orderId, String username);
}
