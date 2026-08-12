package com.factoryflow.exception;

import org.springframework.http.HttpStatus;

import java.io.Serial;

public class InternalServerErrorException extends ApiException {

    @Serial
    private static final long serialVersionUID = 1L;

    public InternalServerErrorException(String message) {
        super(HttpStatus.INTERNAL_SERVER_ERROR, "internal-error", message);
    }

    public InternalServerErrorException(String message, Throwable cause) {
        super(HttpStatus.INTERNAL_SERVER_ERROR, "internal-error", message, cause);
    }
}
