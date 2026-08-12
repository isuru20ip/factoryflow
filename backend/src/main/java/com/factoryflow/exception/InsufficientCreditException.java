package com.factoryflow.exception;

import org.springframework.http.HttpStatus;

public class InsufficientCreditException extends ApiException {

    public InsufficientCreditException(String message) {
        super(HttpStatus.CONFLICT, "insufficient-credit", message);
    }
}
