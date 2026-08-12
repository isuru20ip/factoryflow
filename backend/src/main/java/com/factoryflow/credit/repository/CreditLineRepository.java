package com.factoryflow.credit.repository;

import com.factoryflow.credit.entity.CreditLine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CreditLineRepository extends JpaRepository<CreditLine, UUID> {

    Optional<CreditLine> findByBuyerIdAndCurrency(UUID buyerId, String currency);
}
