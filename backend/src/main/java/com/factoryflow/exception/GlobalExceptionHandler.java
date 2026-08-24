package com.factoryflow.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String ERROR_BASE_URL = "https://factoryflow.dev/errors";

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidationException(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = createProblemDetail(
                HttpStatus.BAD_REQUEST,
                "validation-failed",
                "Validation failed",
                "One or more request fields are invalid.",
                request
        );

        Map<String, List<String>> errors = new LinkedHashMap<>();

        exception.getBindingResult().getFieldErrors().forEach(fieldError ->
                errors.computeIfAbsent(fieldError.getField(), k -> new ArrayList<>())
                        .add(fieldError.getDefaultMessage())
        );

        exception.getBindingResult().getGlobalErrors().forEach(globalError ->
                errors.computeIfAbsent(globalError.getObjectName(), k -> new ArrayList<>())
                        .add(globalError.getDefaultMessage())
        );

        problem.setProperty("errors", errors);

        return ResponseEntity
                .status(problem.getStatus())
                .body(problem);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ProblemDetail> handleConstraintViolation(
            ConstraintViolationException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = createProblemDetail(
                HttpStatus.BAD_REQUEST,
                "constraint-violation",
                "Validation failed",
                "One or more constraints were violated.",
                request
        );

        Map<String, List<String>> errors = new LinkedHashMap<>();
        exception.getConstraintViolations().forEach(violation -> {
            String propertyPath = violation.getPropertyPath().toString();
            errors.computeIfAbsent(propertyPath, k -> new ArrayList<>())
                    .add(violation.getMessage());
        });
        problem.setProperty("errors", errors);

        return ResponseEntity
                .status(problem.getStatus())
                .body(problem);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleHttpMessageNotReadable(
            HttpMessageNotReadableException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = createProblemDetail(
                HttpStatus.BAD_REQUEST,
                "malformed-request",
                "Malformed request",
                "The request body could not be read.",
                request
        );

        return ResponseEntity
                .status(problem.getStatus())
                .body(problem);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> handleMethodArgumentTypeMismatch(
            MethodArgumentTypeMismatchException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = createProblemDetail(
                HttpStatus.BAD_REQUEST,
                "invalid-request-parameter",
                "Invalid request parameter",
                "A request parameter has an invalid type or format.",
                request
        );

        return ResponseEntity
                .status(problem.getStatus())
                .body(problem);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ProblemDetail> handleMissingServletRequestParameter(
            MissingServletRequestParameterException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = createProblemDetail(
                HttpStatus.BAD_REQUEST,
                "missing-request-parameter",
                "Missing request parameter",
                exception.getMessage(),
                request
        );

        return ResponseEntity
                .status(problem.getStatus())
                .body(problem);
    }

    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public ResponseEntity<ProblemDetail> handleNotFound(
            Exception exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = createProblemDetail(
                HttpStatus.NOT_FOUND,
                "resource-not-found",
                "Resource not found",
                exception.getMessage(),
                request
        );

        return ResponseEntity
                .status(problem.getStatus())
                .body(problem);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ProblemDetail> handleHttpRequestMethodNotSupported(
            HttpRequestMethodNotSupportedException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = createProblemDetail(
                HttpStatus.METHOD_NOT_ALLOWED,
                "method-not-allowed",
                "Method not allowed",
                exception.getMessage(),
                request
        );

        return ResponseEntity
                .status(problem.getStatus())
                .body(problem);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ProblemDetail> handleHttpMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = createProblemDetail(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "unsupported-media-type",
                "Unsupported media type",
                exception.getMessage(),
                request
        );

        return ResponseEntity
                .status(problem.getStatus())
                .body(problem);
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<ProblemDetail> handleIllegalStateOrArgument(
            RuntimeException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = createProblemDetail(
                HttpStatus.BAD_REQUEST,
                "invalid-request",
                "Invalid request",
                exception.getMessage(),
                request
        );

        return ResponseEntity
                .status(problem.getStatus())
                .body(problem);
    }

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ProblemDetail> handleApiException(
            ApiException exception,
            HttpServletRequest request
    ) {
        String title = exception.getTitle() != null ? exception.getTitle() : exception.getStatus().getReasonPhrase();
        ProblemDetail problem = createProblemDetail(
                exception.getStatus(),
                exception.getType(),
                title,
                exception.getMessage(),
                request
        );

        if (exception.getStatus().is5xxServerError()) {
            log.error("Server error: {}", exception.getMessage(), exception);
        } else {
            log.warn("API exception [{}]: {}", exception.getStatus(), exception.getMessage());
        }

        return ResponseEntity
                .status(problem.getStatus())
                .body(problem);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetail> handleAuthenticationException(
            AuthenticationException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = createProblemDetail(
                HttpStatus.UNAUTHORIZED,
                "unauthorized",
                "Unauthorized",
                exception.getMessage(),
                request
        );

        return ResponseEntity
                .status(problem.getStatus())
                .body(problem);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleAccessDeniedException(
            AccessDeniedException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = createProblemDetail(
                HttpStatus.FORBIDDEN,
                "forbidden",
                "Forbidden",
                "You do not have permission to access this resource.",
                request
        );

        return ResponseEntity
                .status(problem.getStatus())
                .body(problem);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDataIntegrityViolation(
            DataIntegrityViolationException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = createProblemDetail(
                HttpStatus.CONFLICT,
                "data-integrity-violation",
                "Data conflict",
                "The request conflicts with the current state of the data.",
                request
        );

        return ResponseEntity
                .status(problem.getStatus())
                .body(problem);
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ProblemDetail> handleOptimisticLockingFailure(
            ObjectOptimisticLockingFailureException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = createProblemDetail(
                HttpStatus.CONFLICT,
                "data-concurrent-modification",
                "Concurrent modification detected",
                "The resource was modified by another transaction. Please retry your request.",
                request
        );

        return ResponseEntity
                .status(problem.getStatus())
                .body(problem);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpectedException(
            Exception exception,
            HttpServletRequest request
    ) {
        log.error("Unexpected application error", exception);

        ProblemDetail problem = createProblemDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "internal-error",
                "Internal server error",
                "An unexpected error occurred.",
                request
        );

        return ResponseEntity
                .status(problem.getStatus())
                .body(problem);
    }

    private ProblemDetail createProblemDetail(
            HttpStatus status,
            String type,
            String title,
            String detail,
            HttpServletRequest request
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setType(URI.create(ERROR_BASE_URL + "/" + type));
        problem.setProperty("timestamp", Instant.now());

        if (request != null && request.getRequestURI() != null) {
            try {
                problem.setInstance(URI.create(request.getRequestURI()));
            } catch (IllegalArgumentException e) {
                log.warn("Invalid request URI for problem detail instance: {}", request.getRequestURI());
            }
        }

        return problem;
    }
}