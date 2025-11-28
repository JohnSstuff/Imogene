package uk.ac.kent.imogenegaservice.model;

/**
 * Request object used to reference a specific GA session.
 *
 * @param sessionID the unique identifier of the GA session
 */
public record GASessionRequest(String sessionID) {}