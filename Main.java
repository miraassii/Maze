package org.example;
import java.util.Arrays;
import java.util.List;


public class Main {

    public static void main(String[] args) {
        String dataPath = "C:\\Users\\miraa\\Desktop\\AI_PROJECT_Final\\AI_PROJECT_Final\\AI_PROJECT\\src\\main\\resources\\Data.xlsx";
        ExcelDataLoader.TrainingData rawData = ExcelDataLoader.loadTrainingData(dataPath);

        List<double[]> features = rawData.features.stream()
                .map(Main::normalizeFeatures)
                .toList();
        List<Integer> labels = rawData.labels;



        Perceptron perceptron = new Perceptron(3, 0.1, 1000); 
        perceptron.train(features, labels);

        verifyPerfectTraining(perceptron, features, labels);

        testPrediction(perceptron, "Grass plain", new double[]{0, 5, 8});
        testPrediction(perceptron, "Shallow water", new double[]{1, 2, 5});
        testPrediction(perceptron, "Near obstacle", new double[]{0, 3, 1});
    }

    private static double[] normalizeFeatures(double[] features) {
        return new double[]{
                features[0],         
                features[1] / 10.0, 
                features[2] / 10.0   
        };
    }

//    private static void printDataStats(List<double[]> features, List<Integer> labels) {
//        long safeCount = labels.stream().filter(l -> l == 1).count();
//        System.out.println("=== Data Summary ===");
//        System.out.printf("Total samples: %d (Safe: %d, Unsafe: %d)\n",
//                labels.size(), safeCount, labels.size() - safeCount);
//
//        System.out.println("\nFirst 3 samples:");
//        for (int i = 0; i < 3 && i < features.size(); i++) {
//            System.out.printf("%2d: %-20s → %d\n",
//                    i + 1,
//                    Arrays.toString(features.get(i)),
//                    labels.get(i));
//        }
//    }

    private static void verifyPerfectTraining(Perceptron perceptron,
                                              List<double[]> features,
                                              List<Integer> labels) {
        System.out.println("\n=== Verification ===");
        int errors = 0;
        for (int i = 0; i < features.size(); i++) {
            if (perceptron.predict(features.get(i)) != labels.get(i)) {
                errors++;
                System.out.printf("Error on sample %d: %s → Predicted: %d, Actual: %d\n",
                        i,
                        Arrays.toString(features.get(i)),
                        perceptron.predict(features.get(i)),
                        labels.get(i));
            }
        }

        if (errors == 0) {
            System.out.println("✓ Perfect classification achieved");
        } else {
            System.out.printf("! %d classification errors remain\n", errors);
        }
    }

    private static void testPrediction(Perceptron perceptron, String description, double[] features) {
        double[] normalized = normalizeFeatures(features);
        int prediction = perceptron.predict(normalized);
        String safety = prediction == 1 ? "SAFE" : "UNSAFE";
        System.out.printf("%-15s - Terrain: %.0f, Elev: %4.1f, Dist: %4.1f → %-6s\n",
                description,
                features[0],
                features[1],
                features[2],
                safety);
    }
}