package com.factoryflow.exception;

import org.springframework.http.HttpStatus;

public class CurrencyConversionNotFoundException extends ApiException {

    public CurrencyConversionNotFoundException(String message) {
        super(HttpStatus.BAD_REQUEST, "currency-conversion-not-found", message);
    }
}
