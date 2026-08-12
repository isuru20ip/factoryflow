package com.factoryflow.order.dto;

import com.factoryflow.order.entity.OrderType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record EstimateOrderRequest(

        @NotNull
        OrderType orderType,

        @NotEmpty
        @Valid
        List<OrderItemRequest> items

) {
}
