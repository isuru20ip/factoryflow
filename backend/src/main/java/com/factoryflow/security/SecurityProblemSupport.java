package com.factoryflow.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;

@Component
public class SecurityProblemSupport implements AuthenticationEntryPoint, AccessDeniedHandler {

    private static final String ERROR_BASE_URL = "https://factoryflow.dev/errors";

    private final ObjectMapper objectMapper;

    public SecurityProblemSupport(tools.jackson.databind.ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException, ServletException {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                "Authentication is required to access this resource."
        );

        problem.setTitle("Unauthorized");
        problem.setType(URI.create(ERROR_BASE_URL + "/unauthorized"));
        problem.setInstance(URI.create(request.getRequestURI()));

        writeResponse(response, HttpServletResponse.SC_UNAUTHORIZED, problem);
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException
    ) throws IOException, ServletException {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN,
                "You do not have permission to access this resource."
        );

        problem.setTitle("Forbidden");
        problem.setType(URI.create(ERROR_BASE_URL + "/forbidden"));
        problem.setInstance(URI.create(request.getRequestURI()));

        writeResponse(response, HttpServletResponse.SC_FORBIDDEN, problem);
    }

    private void writeResponse(
            HttpServletResponse response,
            int status,
            ProblemDetail problem
    ) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), problem);
    }
}