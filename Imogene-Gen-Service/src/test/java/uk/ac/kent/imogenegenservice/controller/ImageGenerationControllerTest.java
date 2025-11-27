package uk.ac.kent.imogenegenservice.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import uk.ac.kent.imogenegenservice.model.FilterResponse;
import uk.ac.kent.imogenegenservice.service.ImageGenerationService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ImageGenerationControllerTest {

    @Mock
    private ImageGenerationService generationService;

    @InjectMocks
    private ImageGenerationController controller;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void randomBitmap_shouldReturnImage() {
        int[][][] dummyImage = new int[100][100][3];
        when(generationService.generateRandomBitmap(100, 100)).thenReturn(dummyImage);

        ResponseEntity<FilterResponse> response = controller.randomBitmap(100, 100);

        assertThat(response.getBody()).isNotNull();
        verify(generationService).generateRandomBitmap(100, 100);
    }

    @Test
    void randomColour_shouldReturnImage() {
        int[][][] dummyImage = new int[100][100][3];
        when(generationService.generateRandomColour(100, 100)).thenReturn(dummyImage);

        ResponseEntity<FilterResponse> response = controller.randomColour(100, 100);

        assertThat(response.getBody()).isNotNull();
        verify(generationService).generateRandomColour(100, 100);
    }
}
