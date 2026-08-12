package com.factoryflow.scheduling.repository;

import com.factoryflow.scheduling.entity.ProductionJob;
import com.factoryflow.scheduling.entity.ProductionJobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductionJobRepository extends JpaRepository<ProductionJob, UUID> {

    Optional<ProductionJob> findByOrderId(UUID orderId);

    boolean existsByOrderId(UUID orderId);

    List<ProductionJob> findByStatus(ProductionJobStatus status);

    @Query("""
            SELECT COALESCE(SUM(job.totalUnits), 0)
            FROM ProductionJob job
            WHERE job.status = :status
            """)
    long sumTotalUnitsByStatus(@Param("status") ProductionJobStatus status);

    @Query("""
            SELECT COALESCE(SUM(job.totalUnits), 0)
            FROM ProductionJob job
            WHERE job.status IN :statuses
            """)
    long sumTotalUnitsByStatusIn(@Param("statuses") List<ProductionJobStatus> statuses);
}
