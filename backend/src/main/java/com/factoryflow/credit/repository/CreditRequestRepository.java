package com.factoryflow.credit.repository;

import com.factoryflow.credit.entity.CreditRequest;
import com.factoryflow.credit.entity.CreditRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CreditRequestRepository extends JpaRepository<CreditRequest, UUID> {

    List<CreditRequest> findByBuyerId(UUID buyerId);

    List<CreditRequest> findByStatus(CreditRequestStatus status);
}
