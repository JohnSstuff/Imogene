
import org.junit.jupiter.api.*;
import uk.ac.kent.API.FilterConnector;
import uk.ac.kent.API.GAConnector;
import uk.ac.kent.API.GenerationConnector;
import uk.ac.kent.gen.BitMapImage;
import uk.ac.kent.backend.BackendApplication;


import java.io.IOException;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A professional integration test suite for the Imogene API using JUnit 5.
 * This class programmatically starts and stops the backend server to ensure
 * that tests are self-contained, automated, and reliable.
 */
@Disabled
@Deprecated(forRemoval = true)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class APITest {

    private Thread serverThread;

    /**
     * Starts the backend server in a separate thread before any tests are run.
     * The @BeforeAll annotation ensures this runs only once for the entire class.
     */
    @BeforeAll
    void startServer() {
        serverThread = new Thread(() -> {
            try {
                BackendApplication.main(new String[]{});
            } catch (IOException e) {
                // This will cause tests to fail if the server can't start, which is correct.
                e.printStackTrace();
            }
        });
        serverThread.start();
        try {
            // Give the server a moment to initialize before running tests.
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("JUNIT: Backend server started for integration tests.");
    }

    /**
     * Stops the backend server thread after all tests have completed.
     * The @AfterAll annotation ensures this runs only once after all tests are done.
     */
    @AfterAll
    void stopServer() {
        if (serverThread != null) {
            serverThread.interrupt();
        }
        System.out.println("JUNIT: Backend server stopped.");
    }

    // --- Filter & Generation Tests ---

    @Test
    @DisplayName("API Test: /generate endpoint should create an image with correct dimensions")
    void testGenerationEndpoint() {
        assertDoesNotThrow(() -> {
            BitMapImage image = GenerationConnector.requestGeneration(GenerationConnector.RANDOM_BITMAP, 30, 40);
            assertNotNull(image, "Generated image should not be null.");
            assertEquals(30, image.getHeight(), "Image height should match the request.");
            assertEquals(40, image.getWidth(), "Image width should match the request.");
        }, "The generation connector should not throw an exception.");
    }

    @Test
    @DisplayName("API Test: Grayscale filter should make R, G, and B channels equal")
    void testGrayscaleFilter() throws Exception {
        // Arrange
        BitMapImage original = new BitMapImage(1, 1);
        original.setPixel(0, 0, 50, 100, 150); // A distinct color

        // Act
        BitMapImage filtered = FilterConnector.requestFilter(FilterConnector.FILTER_GRAYSCALE, original);

        // Assert
        int[] pixel = filtered.getRgb()[0][0];
        assertEquals(pixel[0], pixel[1], "In grayscale, Red and Green channels must be equal.");
        assertEquals(pixel[1], pixel[2], "In grayscale, Green and Blue channels must be equal.");
    }

    // --- Genetic Algorithm Workflow Tests ---

    @Test
    @DisplayName("API Test: Full Remote GA Workflow should succeed")
    void testGA_fullLifecycle() {
        // Arrange: Define parameters for a simple, fast remote GA session
        String paramsJson = String.format(
                "{\"height\":20, \"width\":20, \"populationSize\":50, \"elite\":2, \"regeneration\":5, " +
                        "\"generationFunction\":\"Random Pixels\", \"fitnessFunction\":\"Checkerboard\", \"fitnessFunctionImagePath\":\"\", " +
                        "\"selectionFunction\":\"Roulette Wheel\", \"crossoverFunction\":\"Pixelwise RGB\", \"mutationFunction\":\"Random Pixels Randomization\"}"
        );

        // Act & Assert: The entire lifecycle should execute without throwing an exception.
        assertDoesNotThrow(() -> {
            // 1. Start the session
            String sessionID = GAConnector.startGA(paramsJson);
            assertNotNull(sessionID, "Session ID from /ga/start should not be null.");
            assertFalse(sessionID.isEmpty(), "Session ID should not be empty.");

            // 2. Run a step and get the first image
            BitMapImage firstImage = GAConnector.nextGA(sessionID);
            assertNotNull(firstImage, "First image from GA should not be null.");
            assertEquals(20, firstImage.getHeight());

            // 3. Run another step to verify progress
            BitMapImage secondImage = GAConnector.nextGA(sessionID);
            assertNotNull(secondImage, "Second image from GA should not be null.");
            assertNotEquals(Arrays.deepToString(firstImage.getRgb()), Arrays.deepToString(secondImage.getRgb()),
                    "Consecutive GA steps should produce different images, indicating progress.");

            // 4. Stop the session
            GAConnector.stopGA(sessionID);
        }, "The entire GA lifecycle should execute without throwing an exception.");
    }

    @Test
    @DisplayName("API Test: /ga/next should fail with 404 for an invalid session ID")
    void testGA_invalidSessionError() {
        // Arrange
        String invalidSessionId = "this-is-not-a-real-session-id";

        // Act & Assert: We expect an IOException because the server will return an error code (404)
        Exception exception = assertThrows(IOException.class, () -> {
            GAConnector.nextGA(invalidSessionId);
        }, "Calling /ga/next with an invalid ID should throw an IOException.");

        // Further assert that the error message contains the expected status code
        assertTrue(exception.getMessage().contains("404"), "The error message for an invalid session should contain the status code 404.");
    }

    @Test
    @DisplayName("API Test: /ga/start should fail for invalid parameters")
    void testGA_invalidStartParametersError() {
        // Arrange: Create a JSON string with a fitness function that does not exist
        String badParamsJson = "{\"height\":20, \"width\":20, \"populationSize\":50, \"fitnessFunction\":\"NonExistentFunction\"}";

        // Act & Assert: Expect an exception when trying to start a session with bad data
        Exception exception = assertThrows(IOException.class, () -> {
            GAConnector.startGA(badParamsJson);
        }, "Calling /ga/start with invalid parameters should throw an IOException.");

        // The server should respond with a 4xx or 5xx error code
        String message = exception.getMessage().toLowerCase();
        assertTrue(message.contains("400") || message.contains("500"),
                "The error message for invalid start parameters should indicate a client or server error (400 or 500).");
    }
}