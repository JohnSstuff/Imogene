package uk.ac.kent.imogenegenservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response model representing the result of applying an image filter.
 *
 * <p>The filtered image is stored as a 3D RGB array with the structure
 * {@code [height][width][3]}.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FilterResponse {

    /**
     * The filtered image represented as a 3D RGB array.
     */
    private int[][][] image;
}