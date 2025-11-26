package uk.ac.kent.GA.mutation;

import uk.ac.kent.gen.IndividualImage;
import uk.ac.kent.gen.ImageUtils;

import java.io.Serializable;


/**
 * A simple mutation that just applies the smooth filter to the
 * entire image. Can be useful as part of the ensemble mutation
 * function as it reduces the noise on large textures by sacrificing
 * some edge clarity.
 */

public class SmoothMutation extends MutationFunction implements Serializable {

    // TODO: add parameters for the weights in the smooth mask
    public SmoothMutation(double mutationProbability) {
        super(mutationProbability);
    }

    protected IndividualImage mutationAttempt(IndividualImage image) {
        IndividualImage smoothed = new IndividualImage(ImageUtils.smoothFilter(image.getImage()));
        return smoothed;
    }
}
