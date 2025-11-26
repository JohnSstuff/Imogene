package uk.ac.kent.GA.fitness.adjustment;

import uk.ac.kent.gen.IndividualImage;

import java.io.Serializable;

/**
 * A placeholder class that can be used when no fitness adjustments are required.
 */
public class NoAdjustment extends FitnessAdjustment implements Serializable {

    public void adjust(IndividualImage[] population) {
        // Do nothing
    }
}
