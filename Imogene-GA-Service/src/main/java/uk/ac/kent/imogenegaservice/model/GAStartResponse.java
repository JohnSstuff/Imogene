package uk.ac.kent.imogenegaservice.model;


/**
 * Response returned when a GA session is successfully started.
 *
 * @param sessionID the unique identifier of the newly created GA session
 */
public record GAStartResponse(String sessionID) {}