package com.factoryflow.exception;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;

import java.net.URI;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ExceptionPackageTest {

    private final GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();

    @Test
    void testApiExceptionSubclassesAndConstructors() {
        BadRequestException badRequest = new BadRequestException("Invalid input", new RuntimeException("root cause"));
        assertThat(badRequest.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(badRequest.getType()).isEqualTo("bad-request");
        assertThat(badRequest.getTitle()).isEqualTo("Bad Request");
        assertThat(badRequest.getMessage()).isEqualTo("Invalid input");
        assertThat(badRequest.getCause()).isNotNull();

        ConflictException conflict = new ConflictException("Duplicate user");
        assertThat(conflict.getStatus()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(conflict.getType()).isEqualTo("conflict");

        UnauthorizedException unauthorized = new UnauthorizedException("Token expired");
        assertThat(unauthorized.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(unauthorized.getType()).isEqualTo("unauthorized");

        ForbiddenException forbidden = new ForbiddenException("No access");
        assertThat(forbidden.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(forbidden.getType()).isEqualTo("forbidden");

        UnprocessableEntityException unprocessable = new UnprocessableEntityException("Unprocessable business rule");
        assertThat(unprocessable.getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
        assertThat(unprocessable.getType()).isEqualTo("unprocessable-entity");

        InternalServerErrorException serverError = new InternalServerErrorException("Unexpected server failure");
        assertThat(serverError.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(serverError.getType()).isEqualTo("internal-error");
    }

    @Test
    void testResourceNotFoundExceptionConstructors() {
        ResourceNotFoundException ex1 = new ResourceNotFoundException("Simple message");
        assertThat(ex1.getMessage()).isEqualTo("Simple message");
        assertThat(ex1.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);

        ResourceNotFoundException ex2 = new ResourceNotFoundException("User", 123);
        assertThat(ex2.getMessage()).isEqualTo("User with identifier '123' not found");

        ResourceNotFoundException ex3 = new ResourceNotFoundException("User", "email", "test@example.com");
        assertThat(ex3.getMessage()).isEqualTo("User not found with email: 'test@example.com'");
    }

    @Test
    void testGlobalExceptionHandlerHandlesApiException() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/users/999");
        ResourceNotFoundException ex = new ResourceNotFoundException("User", 999);

        ResponseEntity<ProblemDetail> response = exceptionHandler.handleApiException(ex, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        ProblemDetail body = response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
        assertThat(body.getTitle()).isEqualTo("Not Found");
        assertThat(body.getDetail()).isEqualTo("User with identifier '999' not found");
        assertThat(body.getType()).isEqualTo(URI.create("https://factoryflow.dev/errors/resource-not-found"));
        assertThat(body.getInstance()).isEqualTo(URI.create("/api/users/999"));
        assertThat(body.getProperties()).containsKey("timestamp");
    }

    @Test
    void testGlobalExceptionHandlerHandlesStandardWebExceptions() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/orders");

        HttpRequestMethodNotSupportedException methodEx = new HttpRequestMethodNotSupportedException("POST");
        ResponseEntity<ProblemDetail> methodRes = exceptionHandler.handleHttpRequestMethodNotSupported(methodEx, request);
        assertThat(methodRes.getStatusCode()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);
        assertThat(methodRes.getBody().getType()).isEqualTo(URI.create("https://factoryflow.dev/errors/method-not-allowed"));

        HttpMediaTypeNotSupportedException mediaEx = new HttpMediaTypeNotSupportedException("application/xml");
        ResponseEntity<ProblemDetail> mediaRes = exceptionHandler.handleHttpMediaTypeNotSupported(mediaEx, request);
        assertThat(mediaRes.getStatusCode()).isEqualTo(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
        assertThat(mediaRes.getBody().getType()).isEqualTo(URI.create("https://factoryflow.dev/errors/unsupported-media-type"));

        MissingServletRequestParameterException paramEx = new MissingServletRequestParameterException("page", "int");
        ResponseEntity<ProblemDetail> paramRes = exceptionHandler.handleMissingServletRequestParameter(paramEx, request);
        assertThat(paramRes.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(paramRes.getBody().getType()).isEqualTo(URI.create("https://factoryflow.dev/errors/missing-request-parameter"));

        ResponseEntity<ProblemDetail> illegalRes = exceptionHandler.handleIllegalStateOrArgument(new IllegalArgumentException("invalid arg"), request);
        assertThat(illegalRes.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(illegalRes.getBody().getType()).isEqualTo(URI.create("https://factoryflow.dev/errors/invalid-request"));
    }

    @Test
    void testGlobalExceptionHandlerHandlesSecurityAndDataExceptions() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/admin");

        ResponseEntity<ProblemDetail> authRes = exceptionHandler.handleAuthenticationException(
                new BadCredentialsException("Bad credentials"), request);
        assertThat(authRes.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

        ResponseEntity<ProblemDetail> accessRes = exceptionHandler.handleAccessDeniedException(
                new AccessDeniedException("Forbidden access"), request);
        assertThat(accessRes.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        ResponseEntity<ProblemDetail> dataRes = exceptionHandler.handleDataIntegrityViolation(
                new DataIntegrityViolationException("unique constraint"), request);
        assertThat(dataRes.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }
}
