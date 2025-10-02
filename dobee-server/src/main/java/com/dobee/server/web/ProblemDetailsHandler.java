package com.dobee.server.web;

import com.dobee.server.web.CorrelationIdFilter;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class ProblemDetailsHandler {

    private static final String CORRELATION_KEY = CorrelationIdFilter.HEADER;
    private static final Logger log = LoggerFactory.getLogger(ProblemDetailsHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("Validation failed");
        problem.setDetail("One or more fields are invalid");
        problem.setProperty("errorCode", ErrorCode.VALIDATION_ERROR.name());
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(err -> fieldErrors.put(err.getField(), err.getDefaultMessage()));
        problem.setProperty("fields", fieldErrors);
        log.warn("Validation failed: fields={}, correlationId={}", fieldErrors, currentCorrelationId());
        return withCorrelation(problem);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_ENTITY);
        problem.setTitle("Semantic validation failed");
        problem.setDetail("One or more constraints were violated");
        problem.setProperty("errorCode", ErrorCode.VALIDATION_ERROR.name());
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getConstraintViolations().forEach(v -> fieldErrors.put(v.getPropertyPath().toString(), v.getMessage()));
        problem.setProperty("fields", fieldErrors);
        log.warn("Constraint violations: fields={}, correlationId={}", fieldErrors, currentCorrelationId());
        return withCorrelation(problem);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleAuth(BadCredentialsException ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.UNAUTHORIZED);
        problem.setTitle("Authentication failed");
        problem.setDetail("Invalid credentials");
        problem.setProperty("errorCode", ErrorCode.AUTHENTICATION_FAILED.name());
        log.warn("Authentication failed: correlationId={}", currentCorrelationId());
        return withCorrelation(problem);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleForbidden(AccessDeniedException ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.FORBIDDEN);
        problem.setTitle("Forbidden");
        problem.setDetail("You do not have permission to perform this action");
        problem.setProperty("errorCode", ErrorCode.FORBIDDEN.name());
        log.warn("Forbidden: correlationId={}", currentCorrelationId());
        return withCorrelation(problem);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ProblemDetail handleMethod(HttpRequestMethodNotSupportedException ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.METHOD_NOT_ALLOWED);
        problem.setTitle("Method not allowed");
        problem.setDetail(ex.getMessage());
        problem.setProperty("errorCode", ErrorCode.METHOD_NOT_ALLOWED.name());
        log.warn("Method not allowed: correlationId={}", currentCorrelationId());
        return withCorrelation(problem);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ProblemDetail handleMedia(HttpMediaTypeNotSupportedException ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
        problem.setTitle("Unsupported media type");
        problem.setDetail(ex.getMessage());
        problem.setProperty("errorCode", ErrorCode.UNSUPPORTED_MEDIA_TYPE.name());
        log.warn("Unsupported media type: correlationId={}", currentCorrelationId());
        return withCorrelation(problem);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneric(Exception ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        problem.setTitle("Internal Server Error");
        problem.setDetail("An unexpected error occurred");
        problem.setProperty("errorCode", ErrorCode.INTERNAL_ERROR.name());
        log.error("Unhandled exception: correlationId={}", currentCorrelationId(), ex);
        return withCorrelation(problem);
    }

    private ProblemDetail withCorrelation(ProblemDetail problem) {
        // Propagate correlation id header value into problem extension for support
        problem.setProperty("correlationId", currentCorrelationId());
        return problem;
    }

    private String currentCorrelationId() {
        String id = MDC.get("correlationId");
        return id != null ? id : "unknown";
    }
}


