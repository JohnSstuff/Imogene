package uk.ac.kent.imogenegaservice.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.CrossOrigin;
import uk.ac.kent.imogenegaservice.model.*;
import uk.ac.kent.imogenegaservice.service.GAService;

/**
 * REST controller that exposes endpoints for managing Genetic Algorithm (GA) sessions.
 *
 * <p>This controller allows clients to start new GA sessions, advance the GA by one generation,
 * and stop existing sessions. Each session is managed by {@link GAService}.</p>
 *
 * <p>Base URL for all endpoints: {@code /api/ga}</p>
 */
@RestController
@RequestMapping("/ga/api/")
@CrossOrigin(origins = "http://localhost:5173")
public class GAController {

    private final GAService gaService;

    /**
     * Constructs a GAController with the specified service.
     *
     * @param gaService the service that manages GA sessions and performs GA operations
     */
    public GAController(GAService gaService) {
        this.gaService = gaService;
    }

    /**
     * Starts a new Genetic Algorithm session with the provided parameters.
     *
     * <p>The GA session parameters are supplied in a {@link GAStartRequest}. A unique
     * session ID is generated and returned in {@link GAStartResponse}.</p>
     *
     * @param request the configuration for the GA session
     * @return a {@link ResponseEntity} containing the generated session ID
     */
    @PostMapping("/start")
    public ResponseEntity<GAStartResponse> startGA(@Valid @RequestBody GAStartRequest request) {
        String sessionID = gaService.startSession(request);
        return ResponseEntity.ok(new GAStartResponse(sessionID));
    }

    /**
     * Executes one generation step of the GA for the given session.
     *
     * <p>Returns the best image from the current generation of the GA. The session ID
     * must correspond to an existing GA session.</p>
     *
     * <p>Responses:</p>
     * <ul>
     *     <li>200 OK - GA step executed successfully and best image returned</li>
     *     <li>404 Not Found - Session ID does not exist (handled by {@link GAControllerAdvice})</li>
     * </ul>
     *
     * @param request the request containing the session ID
     * @return a {@link ResponseEntity} containing the best image in a {@link GANextResponse}
     * @throws IllegalArgumentException if the session ID is invalid (handled globally)
     */
    @PostMapping("/next")
    public ResponseEntity<GANextResponse> nextGeneration(@Valid @RequestBody GASessionRequest request) {
        int[][][] bestImage = gaService.nextGeneration(request.sessionID());
        return ResponseEntity.ok(new GANextResponse(bestImage));
    }

    /**
     * Stops a GA session and removes it from memory.
     *
     * <p>If the session exists, it is stopped and removed; otherwise, a "not found" status
     * is returned. The status is included in {@link GAStopResponse}.</p>
     *
     * @param request the request containing the session ID
     * @return a {@link ResponseEntity} containing the stop status
     */
    @PostMapping("/stop")
    public ResponseEntity<GAStopResponse> stopGA(@RequestBody GASessionRequest request) {
        boolean removed = gaService.stopSession(request.sessionID());
        String status = removed ? "stopped" : "not found";
        return ResponseEntity.ok(new GAStopResponse(status));
    }
}