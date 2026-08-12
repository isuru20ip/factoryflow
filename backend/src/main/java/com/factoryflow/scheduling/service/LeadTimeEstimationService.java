package com.factoryflow.scheduling.service;

import com.factoryflow.order.entity.OrderType;
import com.factoryflow.scheduling.dto.LeadTimeEstimateResponse;

public interface LeadTimeEstimationService {

    LeadTimeEstimateResponse estimate(int totalUnits, OrderType orderType);
}
