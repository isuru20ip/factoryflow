package com.factoryflow.fulfillment.dto;

import jakarta.validation.constraints.Size;

public record DeliverOrderRequest(

        @Size(max = 500)
        String proofOfDeliveryUrl

) {
}
