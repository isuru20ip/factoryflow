package com.factoryflow.exception;

import org.springframework.http.HttpStatus;

import java.io.Serial;

public class BadRequestException extends ApiException {

    @Serial
    private static final long serialVersionUID = 1L;

    public BadRequestException(String message) {
        super(HttpStatus.BAD_REQUEST, "bad-request", message);
    }

    public BadRequestException(String message, Throwable cause) {
        super(HttpStatus.BAD_REQUEST, "bad-request", message, cause);
    }
}