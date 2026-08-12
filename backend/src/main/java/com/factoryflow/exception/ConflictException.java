package com.factoryflow.exception;

import org.springframework.http.HttpStatus;

import java.io.Serial;

public class ConflictException extends ApiException {

    @Serial
    private static final long serialVersionUID = 1L;

    public ConflictException(String message) {
        super(HttpStatus.CONFLICT, "conflict", message);
    }

    public ConflictException(String message, Throwable cause) {
        super(HttpStatus.CONFLICT, "conflict", message, cause);
    }
}