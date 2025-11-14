package uk.ac.kent.imogenegaservice.model;

/**
 * Response returned when a GA session is stopped.
 *
 * @param status a string indicating the result of the stop operation (e.g., "stopped", "failed")
 */
public record GAStopResponse(String status) {}