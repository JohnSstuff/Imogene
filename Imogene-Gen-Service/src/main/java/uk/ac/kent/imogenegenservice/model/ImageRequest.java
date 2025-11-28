package uk.ac.kent.imogenegenservice.model;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request model representing an input image to be processed by a filter.
 *
 * <p>The image is represented as a 3-dimensional RGB array with the
 * structure {@code [height][width][3]}, where each pixel contains
 * red, green, and blue channel values.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImageRequest {

    /**
     * The input image in RGB array form.
     */
    @NotNull(message = "Image data is required")
    private int[][][] image;
}