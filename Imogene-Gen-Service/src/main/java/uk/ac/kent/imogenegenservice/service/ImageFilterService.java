package uk.ac.kent.imogenegenservice.service;

import org.springframework.stereotype.Service;
import uk.ac.kent.gen.BitMapImage;
import uk.ac.kent.gen.ImageUtils;

/**
 * Service for applying various image processing filters to RGB image data.
 *
 * <p>This service accepts an image represented as a 3-dimensional RGB array
 * (height × width × 3) and applies one of several predefined filters, such as
 * grayscale, inversion, smoothing, color rebalancing, or spectral projection.
 * The filtering operations are found in {@link ImageUtils}.</p>
 */
@Service
public class ImageFilterService {

    /**
     * Applies the specified filter to the given RGB image.
     *
     * <p>The filter type determines which transformation from {@link ImageUtils}
     * will be applied. Supported filter types include:</p>
     *
     * <ul>
     *     <li>{@code grayscale}</li>
     *     <li>{@code invert}</li>
     *     <li>{@code smoothsoft}, {@code smoothmedium}, {@code smoothhard}</li>
     *     <li>{@code redrebalance}, {@code greenrebalance}, {@code bluerebalance}</li>
     *     <li>{@code redontogreen}, {@code greenontoblue}, {@code blueontored}</li>
     *     <li>{@code hueontosaturation}, {@code saturationontolightness}, {@code lightnessontohue}</li>
     * </ul>
     *
     * @param type     the name of the filter to apply; must match one of the supported types,
     *                 case-insensitively
     * @param rgbArray the input image as a 3D array (height × width × 3), where each element
     *                 contains the red, green, and blue channel values
     * @return a new 3D RGB array representing the filtered image
     *
     * @throws IllegalArgumentException if the provided filter type is not recognized
     */
    public int[][][] applyFilter(String type, int[][][] rgbArray) {
        BitMapImage image = new BitMapImage(rgbArray);

        image = switch (type.toLowerCase()) {
            case "grayscale" -> ImageUtils.grayscale(image);
            case "invert" -> ImageUtils.invert(image);
            case "smoothsoft" -> ImageUtils.smoothFilter(image, 0.8, 0.025);
            case "smoothmedium" -> ImageUtils.smoothFilter(image, 0.5, 0.0625);
            case "smoothhard" -> ImageUtils.smoothFilter(image, 0.2, 0.1);
            case "redrebalance" -> ImageUtils.rgbBalancing(image, 0.6, 0.2, 0.2);
            case "greenrebalance" -> ImageUtils.rgbBalancing(image, 0.2, 0.6, 0.2);
            case "bluerebalance" -> ImageUtils.rgbBalancing(image, 0.2, 0.2, 0.6);
            case "redontogreen" -> ImageUtils.spectralProjection(image, "Red", "Green");
            case "greenontoblue" -> ImageUtils.spectralProjection(image, "Green", "Blue");
            case "blueontored" -> ImageUtils.spectralProjection(image, "Blue", "Red");
            case "hueontosaturation" -> ImageUtils.spectralProjection(image, "Hue", "Saturation");
            case "saturationontolightness" -> ImageUtils.spectralProjection(image, "Saturation", "Lightness");
            case "lightnessontohue" -> ImageUtils.spectralProjection(image, "Lightness", "Hue");
            default -> throw new IllegalArgumentException("Unknown filter type: " + type);
        };

        return image.getRgb();
    }
}



