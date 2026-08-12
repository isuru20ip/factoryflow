package com.factoryflow.scheduling.service;

import com.factoryflow.fulfillment.dto.FulfillmentOrderResponse;
import com.factoryflow.scheduling.dto.ProductionJobResponse;

import java.util.UUID;

public interface ProductionService {

    ProductionJobResponse startJob(UUID orderId, String username);

    FulfillmentOrderResponse completeJob(UUID orderId, String username);
}
