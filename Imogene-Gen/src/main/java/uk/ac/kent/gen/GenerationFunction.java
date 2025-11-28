package uk.ac.kent.gen;


import java.io.Serializable;

/**
 * Generation functions are used to generate new images. These
 * are used in genetic algorithms to create the individual for
 * the initial population, and to re-generate some new individuals
 * to replace the least fit ones in each generation.
 */
public abstract class GenerationFunction implements Serializable {

    public abstract IndividualImage generate(int height, int width);

}
