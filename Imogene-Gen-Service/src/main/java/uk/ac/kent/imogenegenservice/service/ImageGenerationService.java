package uk.ac.kent.imogenegenservice.service;

import org.springframework.stereotype.Service;
import uk.ac.kent.gen.BitMapImage;
import uk.ac.kent.gen.ImageGenerator;
import uk.ac.kent.gen.RandomColorGeneration;

@Service
public class ImageGenerationService {

    /**
     * Generates a random bitmap image with random pixel colors.
     *
     * @param height the height of the image in pixels
     * @param width the width of the image in pixels
     * @return the RGB array of the generated image
     */
    public int[][][] generateRandomBitmap(int height, int width) {
        BitMapImage image = ImageGenerator.randomPixels(height, width);
        return image.getRgb();
    }

    /**
     * Generates a random color image.
     *
     * @param height the height of the image in pixels
     * @param width the width of the image in pixels
     * @return the RGB array of the generated image
     */
    public int[][][] generateRandomColour(int height, int width) {
        BitMapImage image = new RandomColorGeneration().generate(height, width).getImage();
        return image.getRgb();
    }
}
