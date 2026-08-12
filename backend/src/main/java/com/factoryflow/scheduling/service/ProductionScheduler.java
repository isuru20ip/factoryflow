package com.factoryflow.scheduling.service;

import com.factoryflow.config.SchedulingProperties;
import com.factoryflow.order.entity.Order;
import com.factoryflow.order.entity.OrderType;
import com.factoryflow.scheduling.dto.LeadTimeEstimateResponse;
import com.factoryflow.scheduling.entity.ProductionJob;
import com.factoryflow.scheduling.repository.ProductionJobRepository;
import org.springframework.stereotype.Service;

@Service
public class ProductionScheduler {

    private final LeadTimeEstimationService leadTimeEstimationService;
    private final ProductionJobRepository productionJobRepository;
    private final SchedulingProperties schedulingProperties;

    public ProductionScheduler(
            LeadTimeEstimationService leadTimeEstimationService,
            ProductionJobRepository productionJobRepository,
            SchedulingProperties schedulingProperties
    ) {
        this.leadTimeEstimationService = leadTimeEstimationService;
        this.productionJobRepository = productionJobRepository;
        this.schedulingProperties = schedulingProperties;
    }

    public LeadTimeEstimateResponse schedule(Order order) {
        LeadTimeEstimateResponse estimate = leadTimeEstimationService.estimate(
                order.getTotalUnits(),
                order.getOrderType()
        );

        if (productionJobRepository.existsByOrderId(order.getId())) {
            return estimate;
        }

        int priority = order.getOrderType() == OrderType.FAST_TRACK
                ? schedulingProperties.fastTrackPriority()
                : schedulingProperties.standardPriority();

        ProductionJob job = ProductionJob.create(
                order.getId(),
                priority,
                order.getTotalUnits()
        );

        job.schedule(
                estimate.estimatedStartDate(),
                estimate.estimatedCompletionDate()
        );

        productionJobRepository.save(job);

        return estimate;
    }
}
