package com.example.asyncdemo.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;

import java.time.Instant;
import java.util.Map;

/**
 * Global exception handler for async processing errors.
 *
 * Handles exceptions that occur during asynchronous processing,
 * including timeout exceptions from DeferredResult and Callable.
 *
 * Key Concepts from Course:
 * - Use @ExceptionHandler to handle exceptions during async execution
 * - Handle AsyncRequestTimeoutException for timeout scenarios
 * - Provide meaningful error responses to clients
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handle async request timeout exceptions.
     *
     * Called when an async request exceeds its configured timeout.
     *
     * @param ex The timeout exception
     * @return Error response
     */
    @ExceptionHandler(AsyncRequestTimeoutException.class)
    public ResponseEntity<Map<String, Object>> handleTimeout(AsyncRequestTimeoutException ex) {
        log.warn("Async request timed out: {}", ex.getMessage());

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                        "status", "timeout",
                        "error", "Request timed out",
                        "message", "The request took too long to process. Please try again.",
                        "timestamp", Instant.now().toString()
                ));
    }

    /**
     * Handle generic runtime exceptions during async processing.
     *
     * @param ex The exception
     * @return Error response
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException ex) {
        log.error("Runtime exception during async processing: {}", ex.getMessage());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "status", "error",
                        "error", ex.getClass().getSimpleName(),
                        "message", ex.getMessage(),
                        "timestamp", Instant.now().toString()
                ));
    }

    /**
     * Handle all other exceptions.
     *
     * @param ex The exception
     * @return Error response
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        log.error("Unexpected exception: {}", ex.getMessage(), ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "status", "error",
                        "error", "Internal Server Error",
                        "message", "An unexpected error occurred",
                        "timestamp", Instant.now().toString()
                ));
    }
}
