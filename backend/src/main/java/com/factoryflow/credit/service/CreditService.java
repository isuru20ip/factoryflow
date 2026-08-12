package com.factoryflow.credit.service;

import com.factoryflow.credit.dto.CreditRequestResponse;
import com.factoryflow.credit.dto.CreateCreditRequestRequest;
import com.factoryflow.credit.entity.CreditRequestStatus;

import java.util.List;

import java.util.UUID;

public interface CreditService {

    CreditRequestResponse create(CreateCreditRequestRequest request, String username);

    CreditRequestResponse approve(UUID creditRequestId, String username);

    CreditRequestResponse reject(UUID creditRequestId, String username);

    List<CreditRequestResponse> listByStatus(CreditRequestStatus status, String username);
}
