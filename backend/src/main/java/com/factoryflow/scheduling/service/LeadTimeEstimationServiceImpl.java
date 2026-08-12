package com.factoryflow.scheduling.service;

import com.factoryflow.config.SchedulingProperties;
import com.factoryflow.exception.BadRequestException;
import com.factoryflow.order.entity.OrderType;
import com.factoryflow.scheduling.dto.LeadTimeEstimateResponse;
import com.factoryflow.scheduling.entity.ProductionCapacity;
import com.factoryflow.scheduling.entity.ProductionJobStatus;
import com.factoryflow.scheduling.repository.ProductionCapacityRepository;
import com.factoryflow.scheduling.repository.ProductionJobRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class LeadTimeEstimationServiceImpl implements LeadTimeEstimationService {

    private static final long BASIS_POINTS_DENOMINATOR = 10_000L;

    private final ProductionJobRepository productionJobRepository;
    private final ProductionCapacityRepository productionCapacityRepository;
    private final SchedulingProperties schedulingProperties;

    public LeadTimeEstimationServiceImpl(
            ProductionJobRepository productionJobRepository,
            ProductionCapacityRepository productionCapacityRepository,
            SchedulingProperties schedulingProperties
    ) {
        this.productionJobRepository = productionJobRepository;
        this.productionCapacityRepository = productionCapacityRepository;
        this.schedulingProperties = schedulingProperties;
    }

    @Override
    public LeadTimeEstimateResponse estimate(int totalUnits, OrderType orderType) {
        if (totalUnits <= 0) {
            throw new BadRequestException("Total order units must be positive.");
        }

        long backlogUnits = productionJobRepository.sumTotalUnitsByStatusIn(
                List.of(
                        ProductionJobStatus.QUEUED,
                        ProductionJobStatus.IN_PROGRESS
                )
        );

        long priorityMultiplierBasisPoints = orderType == OrderType.FAST_TRACK
                ? schedulingProperties.fastTrackMultiplierBasisPoints()
                : schedulingProperties.standardMultiplierBasisPoints();

        long scaledRemainingUnits =
                backlogUnits * BASIS_POINTS_DENOMINATOR
                        + (long) totalUnits * priorityMultiplierBasisPoints;

        LocalDate startDate = LocalDate.now();
        int maxLookaheadDays = Math.max(1, schedulingProperties.maxLookaheadDays());
        LocalDate endDate = startDate.plusDays(maxLookaheadDays);

        Map<LocalDate, Integer> capacities = productionCapacityRepository
                .findByCapacityDateBetweenOrderByCapacityDateAsc(startDate, endDate)
                .stream()
                .collect(Collectors.toMap(
                        ProductionCapacity::getCapacityDate,
                        ProductionCapacity::getCapacityUnits
                ));

        int currentDailyCapacity = capacities.getOrDefault(
                startDate,
                schedulingProperties.defaultDailyCapacityUnits()
        );

        int leadTimeDays = 0;
        LocalDate completionDate = startDate;

        while (leadTimeDays < maxLookaheadDays && scaledRemainingUnits > 0) {
            LocalDate day = startDate.plusDays(leadTimeDays);

            int capacityUnits = capacities.getOrDefault(
                    day,
                    schedulingProperties.defaultDailyCapacityUnits()
            );

            long scaledDailyCapacity = (long) capacityUnits * BASIS_POINTS_DENOMINATOR;

            if (scaledDailyCapacity > 0) {
                scaledRemainingUnits -= scaledDailyCapacity;
            }

            leadTimeDays++;
            completionDate = day;
        }

        if (scaledRemainingUnits > 0) {
            leadTimeDays = maxLookaheadDays;
            completionDate = startDate.plusDays(maxLookaheadDays - 1L);
        }

        if (leadTimeDays == 0) {
            leadTimeDays = 1;
            completionDate = startDate;
        }

        return new LeadTimeEstimateResponse(
                totalUnits,
                backlogUnits,
                currentDailyCapacity,
                priorityMultiplierBasisPoints,
                leadTimeDays,
                startDate,
                completionDate
        );
    }
}
