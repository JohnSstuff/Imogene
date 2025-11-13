package uk.ac.kent.imogenegenservice.model;

/**
 * Response model representing the result of applying an image filter.
 *
 * <p>The filtered image is stored as a 3D RGB array with the structure
 * {@code [height][width][3]}.</p>
 */
public class FilterResponse {

    /**
     * The filtered image represented as a 3D RGB array.
     */
    private int[][][] image;

    /**
     * Creates a new response containing a processed image.
     *
     * @param image the filtered image as a 3D RGB array
     */
    public FilterResponse(int[][][] image) {
        this.image = image;
    }

    /**
     * Returns the filtered image.
     *
     * @return a 3D RGB array of the processed image
     */
    public int[][][] getImage() {
        return image;
    }

    /**
     * Sets the filtered image.
     *
     * @param image a 3D RGB array representing the processed image
     */
    public void setImage(int[][][] image) {
        this.image = image;
    }
}
