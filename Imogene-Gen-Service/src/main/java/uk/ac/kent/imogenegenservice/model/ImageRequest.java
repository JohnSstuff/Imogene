package uk.ac.kent.imogenegenservice.model;

/**
 * Request model representing an input image to be processed by a filter.
 *
 * <p>The image is represented as a 3-dimensional RGB array with the
 * structure {@code [height][width][3]}, where each pixel contains
 * red, green, and blue channel values.</p>
 */
public class ImageRequest {

    /**
     * The input image in RGB array form.
     */
    private int[][][] image;

    /**
     * Returns the input image as a 3D RGB array.
     *
     * @return a 3D array representing the image
     */
    public int[][][] getImage() {
        return image;
    }

    /**
     * Sets the input image for processing.
     *
     * @param image a 3D RGB array representing the image
     */
    public void setImage(int[][][] image) {
        this.image = image;
    }
}
