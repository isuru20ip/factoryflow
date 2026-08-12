package com.factoryflow.exception;

import org.springframework.http.HttpStatus;

import java.io.Serial;

public class UnauthorizedException extends ApiException {

    @Serial
    private static final long serialVersionUID = 1L;

    public UnauthorizedException(String message) {
        super(HttpStatus.UNAUTHORIZED, "unauthorized", message);
    }

    public UnauthorizedException(String message, Throwable cause) {
        super(HttpStatus.UNAUTHORIZED, "unauthorized", message, cause);
    }
}