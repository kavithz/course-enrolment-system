package com.kavithpalansuriya.course_enrolment_system.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

// Spring advice catches application and request errors and returns consistent JSON responses
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Convert invalid JSON bodies and path parameter formats into HTTP 400 responses
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleHttpMessageNotReadable(
            HttpMessageNotReadableException exception) {
        Map<String, Object> body = Map.of(
                "status", HttpStatus.BAD_REQUEST.value(),
                "message", "Request body is missing or contains invalid JSON.");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleMethodArgumentTypeMismatch(
            MethodArgumentTypeMismatchException exception) {
        Map<String, Object> body = Map.of(
                "status", HttpStatus.BAD_REQUEST.value(),
                "message", "A path parameter has an invalid format.");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // Java Streams find the first field validation error for the response
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> {
                    String defaultMessage = error.getDefaultMessage();
                    return error.getField() + ": "
                            + (defaultMessage == null || defaultMessage.isBlank()
                                    ? "invalid value"
                                    : defaultMessage);
                })
                .orElse("Request validation failed.");
        Map<String, Object> body = Map.of(
                "status", HttpStatus.BAD_REQUEST.value(),
                "message", message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // Map application exceptions to their matching HTTP status codes
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(BadRequestException exception) {
        return createErrorResponse(HttpStatus.BAD_REQUEST, exception);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(NotFoundException exception) {
        return createErrorResponse(HttpStatus.NOT_FOUND, exception);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<Map<String, Object>> handleConflict(ConflictException exception) {
        return createErrorResponse(HttpStatus.CONFLICT, exception);
    }

    // A violated internal state is reported as HTTP 500
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalState(IllegalStateException exception) {
        return createErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, exception);
    }

    private ResponseEntity<Map<String, Object>> createErrorResponse(
            HttpStatus status,
            RuntimeException exception) {
        String message = exception.getMessage();
        if (message == null || message.isBlank()) {
            message = "An unexpected error occurred.";
        }
        Map<String, Object> body = Map.of(
                "status", status.value(),
                "message", message);
        return ResponseEntity.status(status).body(body);
    }
}
