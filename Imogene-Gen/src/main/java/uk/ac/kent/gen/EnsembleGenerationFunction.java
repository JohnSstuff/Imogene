package uk.ac.kent.gen;



import java.util.ArrayList;

import static uk.ac.kent.gen.ImageGenerator.rng;

public class EnsembleGenerationFunction extends GenerationFunction {

    private final ArrayList<GenerationFunction> functions;
    private final ArrayList<Double> weights;
    private double sumWeights;

    public EnsembleGenerationFunction() {
        functions = new ArrayList<GenerationFunction>();
        weights = new ArrayList<Double>();
    }

    public void addFunction(GenerationFunction function, double weight) {
        functions.add(function);
        weights.add(weight);
        sumWeights += weight;
    }

    @Override
    public IndividualImage generate(int height, int width) {
        double selection = rng.nextDouble();
        int functionIndex = 0;
        selection -= weights.get(functionIndex);
        while(selection > 0) {
            functionIndex++;
            selection -= weights.get(functionIndex);
        }
        GenerationFunction selectedFunction = functions.get(functionIndex);
        return selectedFunction.generate(height, width);
    }
}
