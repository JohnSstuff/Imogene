package uk.ac.kent.imogenegenservice.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.CrossOrigin;
import uk.ac.kent.imogenegenservice.model.ImageRequest;
import uk.ac.kent.imogenegenservice.model.FilterResponse;
import uk.ac.kent.imogenegenservice.service.ImageFilterService;

/**
 * REST controller that exposes endpoints for applying various image filters.
 *
 * <p>Each endpoint corresponds to a specific transformation implemented in
 * {@link ImageFilterService}. Clients submit an {@link ImageRequest} containing
 * a 3D RGB array, and receive a {@link FilterResponse} containing the transformed image.</p>
 *
 * <p>The base URL for all filter endpoints is {@code /api/filter}.</p>
 */
@RestController
@RequestMapping("/gen/api/filter")
@CrossOrigin(origins = "http://localhost:5173")
public class ImageFilterController {

    private final ImageFilterService filterService;

    /**
     * Creates a new controller with the required {@link ImageFilterService}.
     *
     * @param filterService the service responsible for performing image transformations
     */
    public ImageFilterController(ImageFilterService filterService) {
        this.filterService = filterService;
    }

    /**
     * Applies a grayscale filter to the provided image.
     *
     * @param request the input image request containing an RGB array
     * @return the transformed grayscale image
     */
    @PostMapping("/grayscale")
    public ResponseEntity<FilterResponse> grayscale(@Valid @RequestBody ImageRequest request) {
        return apply("grayscale", request);
    }

    /**
     * Applies an inversion filter, producing a color-negative image.
     *
     * @param request the input image request
     * @return the inverted image
     */
    @PostMapping("/invert")
    public ResponseEntity<FilterResponse> invert(@Valid @RequestBody ImageRequest request) {
        return apply("invert", request);
    }

    /**
     * Applies a soft smoothing filter to reduce noise.
     *
     * @param request the input image request
     * @return the smoothed image
     */
    @PostMapping("/smoothsoft")
    public ResponseEntity<FilterResponse> smoothSoft(@Valid @RequestBody ImageRequest request) {
        return apply("smoothsoft", request);
    }

    /**
     * Applies a medium smoothing filter.
     *
     * @param request the input image request
     * @return the smoothed image
     */
    @PostMapping("/smoothmedium")
    public ResponseEntity<FilterResponse> smoothMedium(@Valid @RequestBody ImageRequest request) {
        return apply("smoothmedium", request);
    }

    /**
     * Applies a hard smoothing filter.
     *
     * @param request the input image request
     * @return the smoothed image
     */
    @PostMapping("/smoothhard")
    public ResponseEntity<FilterResponse> smoothHard(@Valid @RequestBody ImageRequest request) {
        return apply("smoothhard", request);
    }

    /**
     * Rebalances the image to emphasize red channel intensity.
     *
     * @param request the input image request
     * @return the color-adjusted image
     */
    @PostMapping("/redrebalance")
    public ResponseEntity<FilterResponse> redRebalance(@Valid @RequestBody ImageRequest request) {
        return apply("redrebalance", request);
    }

    /**
     * Rebalances the image to emphasize green channel intensity.
     *
     * @param request the input image request
     * @return the color-adjusted image
     */
    @PostMapping("/greenrebalance")
    public ResponseEntity<FilterResponse> greenRebalance(@Valid @RequestBody ImageRequest request) {
        return apply("greenrebalance", request);
    }

    /**
     * Rebalances the image to emphasize blue channel intensity.
     *
     * @param request the input image request
     * @return the color-adjusted image
     */
    @PostMapping("/bluerebalance")
    public ResponseEntity<FilterResponse> blueRebalance(@Valid @RequestBody ImageRequest request) {
        return apply("bluerebalance", request);
    }

    /**
     * Projects the red channel onto the green channel.
     *
     * @param request the input image request
     * @return the projected image
     */
    @PostMapping("/redontogreen")
    public ResponseEntity<FilterResponse> redOntoGreen(@Valid @RequestBody ImageRequest request) {
        return apply("redontogreen", request);
    }

    /**
     * Projects the green channel onto the blue channel.
     *
     * @param request the input image request
     * @return the projected image
     */
    @PostMapping("/greenontoblue")
    public ResponseEntity<FilterResponse> greenOntoBlue(@Valid @RequestBody ImageRequest request) {
        return apply("greenontoblue", request);
    }

    /**
     * Projects the blue channel onto the red channel.
     *
     * @param request the input image request
     * @return the projected image
     */
    @PostMapping("/blueontored")
    public ResponseEntity<FilterResponse> blueOntoRed(@Valid @RequestBody ImageRequest request) {
        return apply("blueontored", request);
    }

    /**
     * Projects Hue values onto the Saturation channel in HSL colorspace.
     *
     * @param request the input image request
     * @return the projected image
     */
    @PostMapping("/hueontosaturation")
    public ResponseEntity<FilterResponse> hueOntoSaturation(@Valid @RequestBody ImageRequest request) {
        return apply("hueontosaturation", request);
    }

    /**
     * Projects Saturation values onto the Lightness channel.
     *
     * @param request the input image request
     * @return the projected image
     */
    @PostMapping("/saturationontolightness")
    public ResponseEntity<FilterResponse> saturationOntoLightness(@Valid @RequestBody ImageRequest request) {
        return apply("saturationontolightness", request);
    }

    /**
     * Projects Lightness values onto the Hue channel.
     *
     * @param request the input image request
     * @return the projected image
     */
    @PostMapping("/lightnessontohue")
    public ResponseEntity<FilterResponse> lightnessOntoHue(@Valid @RequestBody ImageRequest request) {
        return apply("lightnessontohue", request);
    }

    /**
     * Helper method that invokes the {@link ImageFilterService} and wraps the response.
     *
     * @param type    the filter type to apply
     * @param request the request containing the input RGB image
     * @return a response containing the filtered image
     */
    private ResponseEntity<FilterResponse> apply(String type, ImageRequest request) {
        int[][][] resultRgb = filterService.applyFilter(type, request.getImage());
        return ResponseEntity.ok(new FilterResponse(resultRgb));
    }
}
