package com.factoryflow.exception;

import org.springframework.http.HttpStatus;

public class InvalidOrderTransitionException extends ApiException {

    public InvalidOrderTransitionException(String message) {
        super(HttpStatus.CONFLICT, "invalid-order-transition", message);
    }
}
