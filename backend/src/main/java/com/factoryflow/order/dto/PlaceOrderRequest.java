package com.factoryflow.order.dto;

import com.factoryflow.order.entity.OrderType;
import com.factoryflow.order.entity.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record PlaceOrderRequest(

        @NotBlank
        @Pattern(regexp = "^[A-Z]{3}$")
        String currency,

        @NotNull
        OrderType orderType,

        @NotNull
        PaymentMethod paymentMethod,

        @NotEmpty
        @Valid
        List<OrderItemRequest> items

) {
}
