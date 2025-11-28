package uk.ac.kent.imogenegaservice.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import uk.ac.kent.imogenegaservice.model.*;
import uk.ac.kent.imogenegaservice.service.GAService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class GAControllerTest {

    @Mock
    private GAService gaService;

    @InjectMocks
    private GAController gaController;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void startGA_shouldReturnSessionID() {
        GAStartRequest request = new GAStartRequest();
        when(gaService.startSession(request)).thenReturn("session123");

        ResponseEntity<GAStartResponse> response = gaController.startGA(request);

        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().sessionID()).isEqualTo("session123");
        verify(gaService).startSession(request);
    }

    @Test
    void nextGeneration_shouldReturnBestImage() {
        String[][][] dummyImage = new String[1][1][3];
        GASessionRequest request = new GASessionRequest("session123");
        when(gaService.nextGeneration("session123")).thenReturn(new int[1][1][3]);

        var response = gaController.nextGeneration(request);

        assertThat(response.getBody()).isNotNull();
        verify(gaService).nextGeneration("session123");
    }

    @Test
    void stopGA_shouldReturnStatus() {
        GASessionRequest request = new GASessionRequest("session123");
        when(gaService.stopSession("session123")).thenReturn(true);

        var response = gaController.stopGA(request);

        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo("stopped");
        verify(gaService).stopSession("session123");
    }
}
