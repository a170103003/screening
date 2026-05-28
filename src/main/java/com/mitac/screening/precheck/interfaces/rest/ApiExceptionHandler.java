package com.mitac.screening.precheck.interfaces.rest;

import jakarta.validation.ConstraintViolationException;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger eventLogger = LoggerFactory.getLogger("eventLogger");

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        eventLogger.warn("precheck.api.validation.error message={},count={}",
                ex.getMessage(),
                ex.getBindingResult().getErrorCount());
        return ResponseEntity.badRequest().body(Map.of(
                "code", "PC400",
                "message", "Invalid request payload",
                "detail", ex.getBindingResult().getErrorCount()
        ));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraint(ConstraintViolationException ex) {
        eventLogger.warn("precheck.api.constraint.error message={}", ex.getMessage());
        return ResponseEntity.badRequest().body(Map.of(
                "code", "PC400",
                "message", "Invalid request",
                "detail", ex.getMessage()
        ));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNoResource(NoResourceFoundException ex) {
        eventLogger.info("precheck.api.resource.not-found message={}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                "code", "PC404",
                "message", "Resource not found",
                "detail", ex.getMessage()
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUnexpected(Exception ex) {
        eventLogger.error("precheck.api.unexpected.error message={}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "code", "PC500",
                "message", "Unexpected error",
                "detail", ex.getMessage()
        ));
    }
}
