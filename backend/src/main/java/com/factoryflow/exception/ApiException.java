package com.factoryflow.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.io.Serial;

@Getter
public abstract class ApiException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final HttpStatus status;
    private final String type;
    private final String title;

    protected ApiException(HttpStatus status, String type, String message) {
        this(status, type, status.getReasonPhrase(), message, null);
    }

    protected ApiException(HttpStatus status, String type, String title, String message) {
        this(status, type, title, message, null);
    }

    protected ApiException(HttpStatus status, String type, String message, Throwable cause) {
        this(status, type, status.getReasonPhrase(), message, cause);
    }

    protected ApiException(HttpStatus status, String type, String title, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
        this.type = type;
        this.title = title;
    }
}