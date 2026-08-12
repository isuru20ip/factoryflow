package com.factoryflow.catalog.repository;

import com.factoryflow.catalog.entity.ProductPrice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductPriceRepository extends JpaRepository<ProductPrice, UUID> {

    Optional<ProductPrice> findByProduct_IdAndCurrencyAndActiveTrue(UUID productId, String currency);

    List<ProductPrice> findByProduct_IdAndActiveTrue(UUID productId);
}
