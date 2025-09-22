package org.example;

import org.apache.poi.ss.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ExcelDataLoader {
    private static final Logger logger = LoggerFactory.getLogger(ExcelDataLoader.class);

    public static class TrainingData {
        public final List<double[]> features;
        public final List<Integer> labels;

        public TrainingData(List<double[]> features, List<Integer> labels) {
            this.features = features;
            this.labels = labels;
        }
    }

    public static TrainingData loadTrainingData(String filePath) {
        List<double[]> features = new ArrayList<>();
        List<Integer> labels = new ArrayList<>();

        try (Workbook workbook = WorkbookFactory.create(new File(filePath))) {
            Sheet sheet = workbook.getSheetAt(0);

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue;

                double[] featureRow = new double[3];
                featureRow[0] = row.getCell(0).getNumericCellValue(); 
                featureRow[1] = row.getCell(1).getNumericCellValue();
                featureRow[2] = row.getCell(2).getNumericCellValue(); 

                features.add(featureRow);
                labels.add((int) row.getCell(3).getNumericCellValue());
            }

            logger.info("Loaded {} training samples", features.size());
        } catch (Exception e) {
            logger.error("Error loading training data from {}", filePath, e);
            throw new RuntimeException("Failed to load training data", e);
        }

        return new TrainingData(features, labels);
    }
}