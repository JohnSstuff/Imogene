package uk.ac.kent.imogenegenservice.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.CrossOrigin;
import uk.ac.kent.imogenegenservice.model.FilterResponse;
import uk.ac.kent.imogenegenservice.service.ImageGenerationService;

@RestController
@RequestMapping("/gen/api/generate")
@CrossOrigin(origins = "http://localhost:5173")
public class ImageGenerationController {

    private final ImageGenerationService generationService;

    /**
     * Constructs an ImageGenerationController with the specified generation service.
     *
     * @param generationService the service that generates images
     */
    public ImageGenerationController(ImageGenerationService generationService) {
        this.generationService = generationService;
    }

    /**
     * Generates a random bitmap image with random pixel colors.
     *
     * @param height the height of the image in pixels
     * @param width the width of the image in pixels
     * @return the generated image wrapped in a response entity
     */
    @GetMapping("/randomBitmap")
    public ResponseEntity<FilterResponse> randomBitmap(
            @RequestParam int height,
            @RequestParam int width) {
        int[][][] resultRgb = generationService.generateRandomBitmap(height, width);
        return ResponseEntity.ok(new FilterResponse(resultRgb));
    }

    /**
     * Generates a random color image.
     *
     * @param height the height of the image in pixels
     * @param width the width of the image in pixels
     * @return the generated image wrapped in a response entity
     */
    @GetMapping("/randomColour")
    public ResponseEntity<FilterResponse> randomColour(
            @RequestParam int height,
            @RequestParam int width) {
        int[][][] resultRgb = generationService.generateRandomColour(height, width);
        return ResponseEntity.ok(new FilterResponse(resultRgb));
    }
}