package com.example.phish.ml;

import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instance;
import weka.core.Instances;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FeatureBuilder {
    public static Instances createStructure() {
        ArrayList<Attribute> attrs = new ArrayList<>();
        // String attribute for text (subject+body)
        attrs.add(new Attribute("text", (List<String>) null));
        // numeric URL features
        attrs.add(new Attribute("num_urls"));
        attrs.add(new Attribute("has_ip"));
        attrs.add(new Attribute("has_suspicious_tld"));
        // class label
        ArrayList<String> classVals = new ArrayList<>();
        classVals.add("legit");
        classVals.add("phish");
        attrs.add(new Attribute("class", classVals));

        Instances inst = new Instances("email_data", attrs, 0);
        inst.setClassIndex(inst.numAttributes() - 1);
        return inst;
    }

    public static Instance makeInstance(String text, Map<String, Double> urlFeats, String label, Instances structure) {
        DenseInstance inst = new DenseInstance(structure.numAttributes());
        inst.setDataset(structure);
        inst.setValue(structure.attribute("text"), text == null ? "" : text);
        inst.setValue(structure.attribute("num_urls"), urlFeats.getOrDefault("num_urls", 0.0));
        inst.setValue(structure.attribute("has_ip"), urlFeats.getOrDefault("has_ip", 0.0));
        inst.setValue(structure.attribute("has_suspicious_tld"), urlFeats.getOrDefault("has_suspicious_tld", 0.0));
        inst.setValue(structure.attribute("class"), label);
        return inst;
    }
}
