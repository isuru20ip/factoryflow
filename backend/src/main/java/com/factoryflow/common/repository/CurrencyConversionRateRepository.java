package com.factoryflow.common.repository;

import com.factoryflow.common.entity.CurrencyConversionRate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CurrencyConversionRateRepository
        extends JpaRepository<CurrencyConversionRate, UUID> {

    Optional<CurrencyConversionRate>
    findFirstByFromCurrencyAndToCurrencyAndActiveTrueOrderByEffectiveAtDesc(
            String fromCurrency,
            String toCurrency
    );
}
