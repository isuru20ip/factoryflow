package com.factoryflow.catalog.service;

import com.factoryflow.catalog.dto.ProductCreateRequest;
import com.factoryflow.catalog.dto.ProductPriceRequest;
import com.factoryflow.catalog.dto.ProductResponse;
import com.factoryflow.catalog.dto.ProductUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface CatalogService {
    Page<ProductResponse> listProducts(boolean includeInactive, Pageable pageable);
    ProductResponse getProduct(UUID id);
    ProductResponse createProduct(ProductCreateRequest request);
    ProductResponse updateProduct(UUID id, ProductUpdateRequest request);
    ProductResponse setPrice(UUID id, ProductPriceRequest request);
}
