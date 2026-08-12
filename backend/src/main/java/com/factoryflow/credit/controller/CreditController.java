package com.factoryflow.credit.controller;

import com.factoryflow.credit.dto.CreditRequestResponse;
import com.factoryflow.credit.dto.CreateCreditRequestRequest;
import com.factoryflow.credit.service.CreditService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import com.factoryflow.credit.entity.CreditRequestStatus;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/credit-requests")
public class CreditController {

    private final CreditService creditService;

    public CreditController(CreditService creditService) {
        this.creditService = creditService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('BUYER_LOCAL', 'BUYER_OVERSEAS')")
    @ResponseStatus(HttpStatus.CREATED)
    public CreditRequestResponse create(
            @Valid @RequestBody CreateCreditRequestRequest request,
            Authentication authentication
    ) {
        return creditService.create(request, authentication.getName());
    }

    @PostMapping("/{creditRequestId}/approve")
    @PreAuthorize("hasAnyRole('MANAGER', 'OWNER')")
    public CreditRequestResponse approve(
            @PathVariable UUID creditRequestId,
            Authentication authentication
    ) {
        return creditService.approve(creditRequestId, authentication.getName());
    }

    @PostMapping("/{creditRequestId}/reject")
    @PreAuthorize("hasAnyRole('MANAGER', 'OWNER')")
    public CreditRequestResponse reject(
            @PathVariable UUID creditRequestId,
            Authentication authentication
    ) {
        return creditService.reject(creditRequestId, authentication.getName());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'OWNER')")
    public List<CreditRequestResponse> list(
            @RequestParam(defaultValue = "PENDING") CreditRequestStatus status,
            Authentication authentication
    ) {
        return creditService.listByStatus(status, authentication.getName());
    }
}
