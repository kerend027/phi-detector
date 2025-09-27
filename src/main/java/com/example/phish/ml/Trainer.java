package com.example.phish.ml;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import weka.classifiers.functions.Logistic;
import weka.classifiers.meta.FilteredClassifier;
import weka.core.Instances;
import weka.core.SerializationHelper;
import weka.filters.unsupervised.attribute.StringToWordVector;

import java.io.*;
import java.util.Map;

public class Trainer {

    /**
     * Expect CSV header: label,subject,body,from
     * where label = phish or legit  (or 1 / 0)
     */
    public static void trainAndSave(String csvPath, String modelPath) throws Exception {
        Instances structure = FeatureBuilder.createStructure();

        try (CSVReader reader = new CSVReader(new FileReader(csvPath))) {
            String[] header = reader.readNext(); // skip header or use it
            String[] line;
            while ((line = reader.readNext()) != null) {
                if (line.length < 3) continue;
                String labelRaw = line[0].trim();
                String subject = line.length > 1 ? line[1] : "";
                String body = line.length > 2 ? line[2] : "";
                String text = Preprocessor.htmlToText((subject == null ? "" : subject) + " " + (body == null ? "" : body));
                Map<String, Double> urlFeats = Preprocessor.urlFeatures(text);
                String label = (labelRaw.equals("1") || labelRaw.equalsIgnoreCase("phish")) ? "phish" : "legit";
                structure.add(FeatureBuilder.makeInstance(text, urlFeats, label, structure));
            }
        } catch (IOException | CsvValidationException e) {
            throw new RuntimeException("Error reading CSV", e);
        }

        // configure TF-IDF
        StringToWordVector stwv = new StringToWordVector();
        stwv.setAttributeIndices("first"); // apply to 'text' attribute (first)
        stwv.setTFTransform(true);
        stwv.setIDFTransform(true);
        stwv.setLowerCaseTokens(true);
        stwv.setOutputWordCounts(true);
        stwv.setWordsToKeep(20000);
        stwv.setInputFormat(structure);

        FilteredClassifier fc = new FilteredClassifier();
        fc.setFilter(stwv);
        fc.setClassifier(new Logistic());
        fc.buildClassifier(structure);

        // create models dir if not exists
        File out = new File(modelPath);
        out.getParentFile().mkdirs();
        SerializationHelper.write(modelPath, fc);

        System.out.println("Training complete. Model saved to: " + modelPath);
    }

    public static void main(String[] args) throws Exception {
        String csv = args.length > 0 ? args[0] : "src/main/resources/data/emails.csv";
        String out = args.length > 1 ? args[1] : "models/phish.model";
        trainAndSave(csv, out);
    }
}
