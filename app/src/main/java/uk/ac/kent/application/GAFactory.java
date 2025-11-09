package uk.ac.kent.application;

import com.GA.crossover.*;
import com.GA.fitness.*;
import com.GA.generation.*;
import com.GA.mutation.*;
import com.GA.selection.*;
import uk.ac.kent.GA.crossover.*;
import uk.ac.kent.GA.fitness.*;
import uk.ac.kent.GA.mutation.*;
import uk.ac.kent.com.GA.crossover.*;
import uk.ac.kent.com.GA.fitness.*;
import uk.ac.kent.GA.generation.GenerationFunction;
import uk.ac.kent.GA.generation.RandomBitmapGeneration;
import uk.ac.kent.GA.generation.RandomColorGeneration;
import uk.ac.kent.com.GA.mutation.*;
import uk.ac.kent.GA.selection.RouletteWheelSelection;
import uk.ac.kent.GA.selection.SelectionFunction;
import uk.ac.kent.GA.selection.TournamentSelection;
import uk.ac.kent.utils.BitMapImage;
import uk.ac.kent.utils.ImageRW;
import java.io.IOException;

public class GAFactory {

    public static final String GENERATION_FUNCTION_RANDOM_PIXELS = "Random Pixels";
    public static final String GENERATION_FUNCTION_RANDOM_COLOUR = "Random Colour";

    public static final String FITNESS_FUNCTION_CHECKERBOARD = "Checkerboard";
    public static final String FITNESS_FUNCTION_IMAGE_LIKENESS_SIMPLE = "Simple image likeness";
    public static final String FITNESS_FUNCTION_IMAGE_LIKENESS_STRONG = "Strong image likeness";
    public static final String FITNESS_FUNCTION_IMAGE_LIKENESS_HUE = "Hue-only image likeness";
    public static final String FITNESS_FUNCTION_IMAGE_LIKENESS_LIGHTNESS = "Lightness-only image likeness";

    public static final String SELECTION_FUNCTION_ROULETTE_WHEEL = "Roulette Wheel";
    public static final String SELECTION_FUNCTION_TOURNAMENT = "Tournament";

    public static final String CROSSOVER_FUNCTION_PIXELWISE_RGB = "Pixelwise RGB";
    public static final String CROSSOVER_FUNCTION_PIXELWISE_HSL = "Pixelwise HSL";
    public static final String CROSSOVER_FUNCTION_PIXELWISE_STRONG = "Strong Pixelwise";

    public static final String MUTATION_FUNCTION_RANDOM_PIXELS_RANDOMIZATION = "Random Pixels Randomization";
    public static final String MUTATION_FUNCTION_RANDOM_PIXELS_ADJUSTMENT = "Random Pixels Adjustment";
    public static final String MUTATION_FUNCTION_STRONG = "Strong pixel adjustments";

    public static GenerationFunction createGenerationFunction(String functionName) {
        if(functionName.equals(GENERATION_FUNCTION_RANDOM_PIXELS)) {
            return new RandomBitmapGeneration();
        }
        if(functionName.equals(GENERATION_FUNCTION_RANDOM_COLOUR)) {
            return new RandomColorGeneration();
        }
        throw new IllegalArgumentException("Unknown Generation Function:" + functionName);
    }

    public static FitnessFunction createFitnessFunction(String functionName, String imagePath, int height, int width) {
        if(functionName.equals(FITNESS_FUNCTION_CHECKERBOARD)) {
            return new CheckerboardFitness();
        }
        if(functionName.equals(FITNESS_FUNCTION_IMAGE_LIKENESS_SIMPLE)) {
            try {
                BitMapImage image = ImageRW.readImage(imagePath);
                return new ImageLikenessFitness(image, height, width, false);
            } catch (IOException e) {
                throw new RuntimeException("Failed to read target image: " + imagePath, e);
            }
        }
        if(functionName.equals(FITNESS_FUNCTION_IMAGE_LIKENESS_STRONG)) {
            try {
                BitMapImage image = ImageRW.readImage(imagePath);
                EnsembleFitnessFunction fitnessFunction = new EnsembleFitnessFunction();
                fitnessFunction.addFunction(new HueLikenessFitness(image, height, width), 0.5);
                fitnessFunction.addFunction(new LightnessLikenessFitness(image, height, width), 0.5);
                fitnessFunction.addFunction(new ImageLikenessFitness(image, height, width, true), 1.5);
                fitnessFunction.addFunction(new ImageLikenessFitness(image, height, width, false), 1.5);
                return fitnessFunction;
            } catch (IOException e) {
                throw new RuntimeException("Failed to read target image: " + imagePath, e);
            }
        }
        if(functionName.equals(FITNESS_FUNCTION_IMAGE_LIKENESS_HUE)) {
            try {
                BitMapImage image = ImageRW.readImage(imagePath);
                return new HueLikenessFitness(image, height, width);
            } catch (IOException e) {
                throw new RuntimeException("Failed to read target image: " + imagePath, e);
            }
        }
        if(functionName.equals(FITNESS_FUNCTION_IMAGE_LIKENESS_LIGHTNESS)) {
            try {
                BitMapImage image = ImageRW.readImage(imagePath);
                return new LightnessLikenessFitness(image, height, width);
            } catch (IOException e) {
                throw new RuntimeException("Failed to read target image: " + imagePath, e);
            }
        }
        throw new IllegalArgumentException("Unknown Fitness Function: " + functionName);
    }

    public static SelectionFunction createSelectionFunction(String functionName) {
        if(functionName.equals(SELECTION_FUNCTION_ROULETTE_WHEEL)) {
            SelectionFunction selectionFunction = new RouletteWheelSelection();
            selectionFunction.makeRanked();
            return selectionFunction;
        }
        if(functionName.equals(SELECTION_FUNCTION_TOURNAMENT)) {
            return new TournamentSelection(5);
        }
        throw new IllegalArgumentException("Unknown Selection Function: " + functionName);
    }

    public static CrossoverFunction createCrossoverFunction(String functionName, FitnessFunction fitnessFunction) {
        if(functionName.equals(CROSSOVER_FUNCTION_PIXELWISE_RGB)) {
            return new PixelwiseRGBCrossover();
        }
        if(functionName.equals(CROSSOVER_FUNCTION_PIXELWISE_HSL)) {
            return new PixelwiseHSLCrossover();
        }
        if(functionName.equals(CROSSOVER_FUNCTION_PIXELWISE_STRONG)) {
            CrossoverFunction crossOverFunction1 = new PixelwiseRGBCrossover();
            crossOverFunction1.makeWeighted();
            crossOverFunction1.makeGreedy(3, fitnessFunction);
            CrossoverFunction crossOverFunction2 = new BlendCrossover();
            crossOverFunction2.makeWeighted();
            EnsembleCrossoverFunction crossoverFunction = new EnsembleCrossoverFunction();
            crossoverFunction.addFunction(crossOverFunction1, 1.0);
            crossoverFunction.addFunction(crossOverFunction2, 0.01);
            return crossoverFunction;
        }
        throw new IllegalArgumentException("Unknown Crossover Function: " + functionName);
    }

    public static MutationFunction createMutationFunction(String functionName, FitnessFunction fitnessFunction) {
        if(functionName.equals(MUTATION_FUNCTION_RANDOM_PIXELS_RANDOMIZATION)) {
            return new RandomPixelsMutation(1.0, 0.1);
        }
        if(functionName.equals(MUTATION_FUNCTION_RANDOM_PIXELS_ADJUSTMENT)) {
            return new RandomPixelAdjustmentsMutation(0.3, 0.1, 5);
        }
        if(functionName.equals(MUTATION_FUNCTION_STRONG)) {
            EnsembleMutation mutationFunction = new EnsembleMutation(1.0);
            MutationFunction mutationFunction1 = new RandomPixelAdjustmentsMutation(1.0, 0.1, 3);
            MutationFunction mutationFunction2 = new SmoothMutation(1.0);
            MutationFunction mutationFunction3 = new RandomPixelsMutation(1.0, 0.1);
            mutationFunction1.makeGreedy(5, fitnessFunction);
            mutationFunction1.makeNoHarm(fitnessFunction);
            mutationFunction2.makeNoHarm(fitnessFunction);
            mutationFunction3.makeGreedy(5, fitnessFunction);
            mutationFunction3.makeNoHarm(fitnessFunction);
            mutationFunction.addFunction(mutationFunction1, 1.0);
            mutationFunction.addFunction(mutationFunction2, 1.0);
            mutationFunction.addFunction(mutationFunction3, 1.0);
            mutationFunction.makeNoHarm(fitnessFunction);
            return mutationFunction;
        }
        throw new IllegalArgumentException("Unknown Mutation Function: " + functionName);
    }

}
