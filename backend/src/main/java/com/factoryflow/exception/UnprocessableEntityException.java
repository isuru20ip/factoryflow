package com.factoryflow.exception;

import org.springframework.http.HttpStatus;

import java.io.Serial;

public class UnprocessableEntityException extends ApiException {

    @Serial
    private static final long serialVersionUID = 1L;

    public UnprocessableEntityException(String message) {
        super(HttpStatus.UNPROCESSABLE_CONTENT, "unprocessable-entity", message);
    }

    public UnprocessableEntityException(String message, Throwable cause) {
        super(HttpStatus.UNPROCESSABLE_CONTENT, "unprocessable-entity", message, cause);
    }
}
