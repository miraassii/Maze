package org.example;


import java.util.Arrays;
import java.util.List;

public class Perceptron {
    private double[] weights; 
    private double learningRate;
    private final int maxEpochs;

    public Perceptron(int inputSize, double learningRate, int maxEpochs) {
        this.weights = new double[inputSize + 1];
        this.learningRate = learningRate;
        this.maxEpochs = maxEpochs;
        initializeWeights();
    }
    public void setWeights(double[] newWeights) {
        if (newWeights.length != this.weights.length) {
            throw new IllegalArgumentException(
                    String.format("Expected %d weights, got %d",
                            this.weights.length, newWeights.length)
            );
        }
        System.arraycopy(newWeights, 0, this.weights, 0, newWeights.length);
    }

    private void initializeWeights() {
        weights[0] = 0.1; 
        weights[1] = -0.5;
        weights[2] = 0.3;  
        weights[3] = 0.4; 
    }

    public int predict(double[] inputs) {
        double sum = weights[0]; 
        for (int i = 0; i < inputs.length; i++) {
            sum += weights[i + 1] * inputs[i];
        }
        return stepFunction(sum);
    }

    private int stepFunction(double x) {
        return x >= 0 ? 1 : 0;
    }

    public void train(List<double[]> features, List<Integer> labels) {
        System.out.println("Initial weights: " + Arrays.toString(weights));

        for (int epoch = 1; epoch <= maxEpochs; epoch++) {
            int errors = 0;

            for (int i = 0; i < features.size(); i++) {
                double[] inputs = features.get(i);
                int target = labels.get(i);
                int prediction = predict(inputs);
                int error = target - prediction;

                if (error != 0) {
                    errors++;
                    updateWeights(inputs, error);

                    if (predict(inputs) != target) {
                        System.out.println("! Failed to correct sample " + i + ", adjusting learning rate");
//
                    }
                }
            }

            if (errors == 0) {
                System.out.printf("Perfect convergence after %d epochs\n", epoch);
                System.out.println("Final weights: " + Arrays.toString(weights));
                return;
            }

            if (epoch % 10 == 0 || epoch == 1) {
                System.out.printf("Epoch %4d - Errors: %3d - Weights: %s\n",
                        epoch, errors, Arrays.toString(weights));
            }
        }

        System.out.println("Warning: Failed to achieve perfect convergence");
        System.out.println("Final weights: " + Arrays.toString(weights));
    }

    private void updateWeights(double[] inputs, int error) {
        weights[0] += learningRate * error;

        for (int i = 0; i < inputs.length; i++) {
            weights[i + 1] += learningRate * error * inputs[i];
        }
    }

    public double[] getWeights() {
        return weights;
    }
}