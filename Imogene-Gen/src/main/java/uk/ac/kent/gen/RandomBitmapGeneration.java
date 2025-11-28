package uk.ac.kent.gen;


import static uk.ac.kent.gen.ImageGenerator.rng;

/**
 * A simple generation function that generates an image where
 * each pixel is completely random.
 */
public class RandomBitmapGeneration extends GenerationFunction {

    public IndividualImage generate(int height, int width) {
        int[][][] rgb = new int[height][width][3];
        for(int y =  0; y < height; y++)
            for(int x =  0; x < width; x++) {
                rgb[y][x][0] = rng.nextInt(256);
                rgb[y][x][1] = rng.nextInt(256);
                rgb[y][x][2] = rng.nextInt(256);
            }
        return new IndividualImage(new BitMapImage(rgb));
    }

}
