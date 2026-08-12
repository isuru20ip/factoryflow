package com.factoryflow.common.service;

public interface CurrencyConversionService {

    long convertToBaseCurrency(String fromCurrency, long amountMinor);
}
