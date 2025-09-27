package com.example.phish.web;

import com.example.phish.ml.Predictor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.PostConstruct;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PredictionController {

    private Predictor predictor;

    @Value("${phish.model.path:models/phish.model}")
    private String modelPath;

    @PostConstruct
    public void init() {
        try {
            predictor = new Predictor(modelPath);
            System.out.println("Loaded model from: " + modelPath);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load model: " + e.getMessage(), e);
        }
    }

    public static class EmailPayload {
        public String subject;
        public String body;
        public String from;
    }

    @PostMapping("/predict")
    public Map<String, Object> predict(@RequestBody EmailPayload p) throws Exception {
        double prob = predictor.predictProb(p.subject, p.body);
        boolean flag = prob >= 0.5;
        return Map.of(
                "phishing_prob", prob,
                "flag", flag
        );
    }
}
