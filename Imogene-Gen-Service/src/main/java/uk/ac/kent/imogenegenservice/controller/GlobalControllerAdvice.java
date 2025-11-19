package uk.ac.kent.imogenegenservice.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Global exception handler for REST controllers.
 *
 * <p>This class intercepts exceptions thrown by controller methods and returns
 * structured error responses with appropriate HTTP status codes.</p>
 */
@Slf4j
@ControllerAdvice
class GlobalControllerAdvice {

    /**
     * Handles {@link IllegalArgumentException} thrown when an invalid filter type
     * or invalid input is provided by the client.
     *
     * @param ex the exception that was thrown
     * @return a {@link ResponseEntity} with HTTP 400 and an error message
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        log.warn("Illegal argument exception: {}", ex.getMessage(), ex);
        return ResponseEntity
                .badRequest()
                .body(new ErrorResponse(ex.getMessage()));
    }

    /**
     * Handles any unexpected or unhandled exception occurring during request
     * processing, returning a generic error response.
     *
     * @return a {@link ResponseEntity} with HTTP 500 and a generic error message
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        log.error("Unhandled exception occurred", ex);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("An error occurred processing the image"));
    }

    /**
     * Simple error response structure containing an error message.
     *
     * @param error the message describing the error
     */
    public record ErrorResponse(String error) {}
}
