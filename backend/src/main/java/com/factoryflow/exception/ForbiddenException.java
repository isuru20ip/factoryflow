package com.factoryflow.exception;

import org.springframework.http.HttpStatus;

import java.io.Serial;

public class ForbiddenException extends ApiException {

    @Serial
    private static final long serialVersionUID = 1L;

    public ForbiddenException(String message) {
        super(HttpStatus.FORBIDDEN, "forbidden", message);
    }

    public ForbiddenException(String message, Throwable cause) {
        super(HttpStatus.FORBIDDEN, "forbidden", message, cause);
    }
}
