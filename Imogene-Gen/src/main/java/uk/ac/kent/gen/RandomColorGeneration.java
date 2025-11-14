package uk.ac.kent.gen;


import static uk.ac.kent.gen.ImageGenerator.rng;

/**
 * A simple generation function that generates an image where
 * each pixel is the same colour. The colour is random.
 */
public class RandomColorGeneration extends GenerationFunction {

    public IndividualImage generate(int height, int width) {
        int[][][] rgb = new int[height][width][3];
        int r = rng.nextInt(256);
        int g = rng.nextInt(256);
        int b = rng.nextInt(256);
        for(int y =  0; y < height; y++)
            for(int x =  0; x < width; x++) {
                rgb[y][x][0] = r;
                rgb[y][x][1] = g;
                rgb[y][x][2] = b;
            }
        return new IndividualImage(new BitMapImage(rgb));
    }

}
