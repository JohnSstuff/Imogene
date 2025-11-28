package uk.ac.kent.imogenegaservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.Instant;
/**
 * Global exception handler for GA-related operations.
 */
@ControllerAdvice
class GAControllerAdvice {
    /**
     * Handles cases where a GA session is not found.
     *
     * @param ex the exception
     * @return a 404 Not Found response
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleSessionNotFound(IllegalArgumentException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(ex.getMessage(), HttpStatus.NOT_FOUND.value(), Instant.now()));
    }

    /**
     * Handles generic exceptions.
     *
     * @param ex the exception
     * @return a 500 Internal Server Error response
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(ex.getMessage(), HttpStatus.NOT_FOUND.value(), Instant.now()));
    }

    /**
     * Simple error response structure containing an error message.
     *
     * @param error the message describing the error
     */
    public record ErrorResponse(String error, int status, Instant timestamp) {}

}
