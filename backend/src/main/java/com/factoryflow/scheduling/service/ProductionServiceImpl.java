package com.factoryflow.scheduling.service;

import com.factoryflow.exception.ResourceNotFoundException;
import com.factoryflow.fulfillment.dto.FulfillmentOrderResponse;
import com.factoryflow.fulfillment.service.FulfillmentService;
import com.factoryflow.identity.service.UserLoader;
import com.factoryflow.scheduling.dto.ProductionJobResponse;
import com.factoryflow.scheduling.entity.ProductionJob;
import com.factoryflow.scheduling.repository.ProductionJobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class ProductionServiceImpl implements ProductionService {

    private final UserLoader userLoader;
    private final ProductionJobRepository productionJobRepository;
    private final FulfillmentService fulfillmentService;

    public ProductionServiceImpl(
            UserLoader userLoader,
            ProductionJobRepository productionJobRepository,
            FulfillmentService fulfillmentService
    ) {
        this.userLoader = userLoader;
        this.productionJobRepository = productionJobRepository;
        this.fulfillmentService = fulfillmentService;
    }

    @Override
    public ProductionJobResponse startJob(UUID orderId, String username) {
        userLoader.getActiveUser(username);

        ProductionJob job = productionJobRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Production job not found."));

        job.start();
        productionJobRepository.save(job);

        return toResponse(job);
    }

    @Override
    public FulfillmentOrderResponse completeJob(UUID orderId, String username) {
        userLoader.getActiveUser(username);

        ProductionJob job = productionJobRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Production job not found."));

        job.complete();
        productionJobRepository.save(job);

        return fulfillmentService.markReadyForPicking(orderId, username);
    }

    private ProductionJobResponse toResponse(ProductionJob job) {
        return new ProductionJobResponse(
                job.getId(),
                job.getOrderId(),
                job.getStatus(),
                job.getPriority(),
                job.getTotalUnits(),
                job.getEstimatedStartDate(),
                job.getEstimatedCompletionDate(),
                job.getActualStartedAt(),
                job.getActualCompletedAt()
        );
    }
}
