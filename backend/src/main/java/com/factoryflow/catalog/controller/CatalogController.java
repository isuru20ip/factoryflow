package com.factoryflow.catalog.controller;

import com.factoryflow.catalog.dto.ProductCreateRequest;
import com.factoryflow.catalog.dto.ProductPriceRequest;
import com.factoryflow.catalog.dto.ProductResponse;
import com.factoryflow.catalog.dto.ProductUpdateRequest;
import com.factoryflow.catalog.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import com.factoryflow.security.SecurityRoles;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public Page<ProductResponse> listActiveProducts(Pageable pageable) {
        return catalogService.listProducts(false, pageable);
    }

    @GetMapping("/all")
    @PreAuthorize(SecurityRoles.IS_STAFF)
    public Page<ProductResponse> listAllProducts(Pageable pageable) {
        return catalogService.listProducts(true, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ProductResponse getProduct(@PathVariable UUID id) {
        return catalogService.getProduct(id);
    }

    @PostMapping
    @PreAuthorize(SecurityRoles.IS_STAFF)
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@Valid @RequestBody ProductCreateRequest request) {
        return catalogService.createProduct(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize(SecurityRoles.IS_STAFF)
    public ProductResponse updateProduct(
            @PathVariable UUID id,
            @Valid @RequestBody ProductUpdateRequest request
    ) {
        return catalogService.updateProduct(id, request);
    }

    @PutMapping("/{id}/prices")
    @PreAuthorize(SecurityRoles.IS_STAFF)
    public ProductResponse setProductPrice(
            @PathVariable UUID id,
            @Valid @RequestBody ProductPriceRequest request
    ) {
        return catalogService.setPrice(id, request);
    }
}
