package com.factoryflow.catalog.service;

import com.factoryflow.catalog.dto.ProductCreateRequest;
import com.factoryflow.catalog.dto.ProductPriceRequest;
import com.factoryflow.catalog.dto.ProductPriceResponse;
import com.factoryflow.catalog.dto.ProductResponse;
import com.factoryflow.catalog.dto.ProductUpdateRequest;
import com.factoryflow.catalog.entity.Product;
import com.factoryflow.catalog.entity.ProductPrice;
import com.factoryflow.catalog.repository.ProductPriceRepository;
import com.factoryflow.catalog.repository.ProductRepository;
import com.factoryflow.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class CatalogServiceImpl implements CatalogService {

    private final ProductRepository productRepository;
    private final ProductPriceRepository productPriceRepository;

    public CatalogServiceImpl(ProductRepository productRepository, ProductPriceRepository productPriceRepository) {
        this.productRepository = productRepository;
        this.productPriceRepository = productPriceRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> listProducts(boolean includeInactive, Pageable pageable) {
        Page<Product> productPage = includeInactive
                ? productRepository.findAll(pageable)
                : productRepository.findByActiveTrueOrderByNameAsc(pageable);
        return productPage.map(this::mapToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProduct(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        return mapToResponse(product);
    }

    @Override
    public ProductResponse createProduct(ProductCreateRequest request) {
        if (productRepository.existsBySku(request.sku())) {
            throw new IllegalArgumentException("Product with SKU already exists: " + request.sku());
        }

        Product product = Product.create(
                request.sku(),
                request.name(),
                request.description(),
                request.imageUrl()
        );

        productRepository.save(product);
        return mapToResponse(product);
    }

    @Override
    public ProductResponse updateProduct(UUID id, ProductUpdateRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        product.setName(request.name());
        product.setDescription(request.description());
        product.setActive(request.active());
        product.setImageUrl(request.imageUrl());

        productRepository.save(product);
        return mapToResponse(product);
    }

    @Override
    public ProductResponse setPrice(UUID id, ProductPriceRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        // Disable existing active price for this currency
        Optional<ProductPrice> existingPrice = productPriceRepository.findByProduct_IdAndCurrencyAndActiveTrue(id, request.currency());
        existingPrice.ifPresent(p -> {
            p.setActive(false);
            productPriceRepository.save(p);
        });

        // Create new price
        ProductPrice newPrice = ProductPrice.create(product, request.currency(), request.unitPriceMinor());
        productPriceRepository.save(newPrice);

        return mapToResponse(product);
    }

    private ProductResponse mapToResponse(Product product) {
        List<ProductPriceResponse> prices = productPriceRepository.findByProduct_IdAndActiveTrue(product.getId())
                .stream()
                .map(price -> new ProductPriceResponse(price.getCurrency(), price.getUnitPriceMinor()))
                .toList();

        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.isActive(),
                product.getImageUrl(),
                prices
        );
    }
}
