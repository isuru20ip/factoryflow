package com.factoryflow.catalog.repository;

import com.factoryflow.catalog.entity.Inventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;
import java.util.UUID;

public interface InventoryRepository extends JpaRepository<Inventory, UUID> {

    @Lock(LockModeType.OPTIMISTIC)
    Optional<Inventory> findByProduct_Id(UUID productId);
}
