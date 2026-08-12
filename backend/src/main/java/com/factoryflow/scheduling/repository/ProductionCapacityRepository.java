package com.factoryflow.scheduling.repository;

import com.factoryflow.scheduling.entity.ProductionCapacity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ProductionCapacityRepository extends JpaRepository<ProductionCapacity, LocalDate> {

    Optional<ProductionCapacity> findByCapacityDate(LocalDate capacityDate);

    List<ProductionCapacity> findByCapacityDateBetweenOrderByCapacityDateAsc(
            LocalDate startDate,
            LocalDate endDate
    );
}
