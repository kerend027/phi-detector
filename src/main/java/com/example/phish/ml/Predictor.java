package com.example.phish.ml;

import weka.classifiers.meta.FilteredClassifier;
import weka.core.Instance;
import weka.core.Instances;
import weka.core.SerializationHelper;

import java.util.Map;

public class Predictor {
    private final FilteredClassifier model;
    private final Instances structure;

    public Predictor(String modelPath) throws Exception {
        model = (FilteredClassifier) SerializationHelper.read(modelPath);
        structure = FeatureBuilder.createStructure();
    }


    public double predictProb(String subject, String body) throws Exception {
        String text = Preprocessor.htmlToText((subject == null ? "" : subject) + " " + (body == null ? "" : body));
        Map<String, Double> feats = Preprocessor.urlFeatures(text);
        Instance inst = FeatureBuilder.makeInstance(text, feats, "legit", structure);
        double[] probs = model.distributionForInstance(inst);
        // class order: legit (index 0), phish (index 1)
        return probs.length > 1 ? probs[1] : 0.0;
    }
}
