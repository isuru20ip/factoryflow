package com.factoryflow.scheduling.controller;

import com.factoryflow.fulfillment.dto.FulfillmentOrderResponse;
import com.factoryflow.scheduling.dto.ProductionJobResponse;
import com.factoryflow.scheduling.service.ProductionService;
import com.factoryflow.security.SecurityRoles;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/production/orders")
public class ProductionController {

    private final ProductionService productionService;

    public ProductionController(ProductionService productionService) {
        this.productionService = productionService;
    }

    @PostMapping("/{orderId}/start")
    @PreAuthorize(SecurityRoles.IS_STAFF)
    public ProductionJobResponse start(
            @PathVariable UUID orderId,
            Authentication authentication
    ) {
        return productionService.startJob(orderId, authentication.getName());
    }

    @PostMapping("/{orderId}/complete")
    @PreAuthorize(SecurityRoles.IS_STAFF)
    public FulfillmentOrderResponse complete(
            @PathVariable UUID orderId,
            Authentication authentication
    ) {
        return productionService.completeJob(orderId, authentication.getName());
    }
}
