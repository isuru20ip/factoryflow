package com.factoryflow.exception;

import org.springframework.http.HttpStatus;

public class InsufficientInventoryException extends ApiException {

    public InsufficientInventoryException(String message) {
        super(HttpStatus.CONFLICT, "insufficient-inventory", message);
    }
}
