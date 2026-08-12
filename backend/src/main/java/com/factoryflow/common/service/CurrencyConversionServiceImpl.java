package com.factoryflow.common.service;

import com.factoryflow.common.entity.CurrencyConversionRate;
import com.factoryflow.common.repository.CurrencyConversionRateRepository;
import com.factoryflow.config.OrderProperties;
import com.factoryflow.exception.BadRequestException;
import com.factoryflow.exception.CurrencyConversionNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CurrencyConversionServiceImpl implements CurrencyConversionService {

    private static final long RATE_DENOMINATOR = 1_000_000L;
    private static final long ROUNDING_OFFSET = 500_000L;

    private final CurrencyConversionRateRepository currencyConversionRateRepository;
    private final OrderProperties orderProperties;

    public CurrencyConversionServiceImpl(
            CurrencyConversionRateRepository currencyConversionRateRepository,
            OrderProperties orderProperties
    ) {
        this.currencyConversionRateRepository = currencyConversionRateRepository;
        this.orderProperties = orderProperties;
    }

    @Override
    public long convertToBaseCurrency(String fromCurrency, long amountMinor) {
        if (amountMinor < 0) {
            throw new BadRequestException("Monetary amount must be non-negative.");
        }

        String baseCurrency = orderProperties.baseCurrency();

        if (fromCurrency.equals(baseCurrency)) {
            return amountMinor;
        }

        CurrencyConversionRate rate = currencyConversionRateRepository
                .findFirstByFromCurrencyAndToCurrencyAndActiveTrueOrderByEffectiveAtDesc(
                        fromCurrency,
                        baseCurrency
                )
                .orElseThrow(() -> new CurrencyConversionNotFoundException(
                        "No active conversion rate found from " + fromCurrency + " to " + baseCurrency + "."
                ));

        return convert(amountMinor, rate.getRateMicros());
    }

    private long convert(long amountMinor, long rateMicros) {
        return (amountMinor * rateMicros + ROUNDING_OFFSET) / RATE_DENOMINATOR;
    }
}
