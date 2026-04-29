package com.example.mobile_project.detector;

import com.example.mobile_project.classifier.RegexClassifier;
import com.example.mobile_project.model.DetectedData;
import com.example.mobile_project.recommendation.RecommendationEngine;

/**
 * Orchestrates the classification, risk assessment, and recommendation generation.
 */
public class DataDetector {
    private final RegexClassifier classifier;
    private final RecommendationEngine recommendationEngine;

    public DataDetector() {
        this.classifier = new RegexClassifier();
        this.recommendationEngine = new RecommendationEngine();
    }

    public DetectedData detect(String key, String value, String location) {
        // 1. Classify the data type
        String type = classifier.classify(value);
        if ("UNKNOWN".equals(type)) {
            type = classifier.classify(key + "=" + value);
        }

        // 2. Evaluate risk level based on type
        String riskLevel = evaluateRisk(type);

        // 3. Generate recommendation
        String recommendation = recommendationEngine.getRecommendation(type);

        // 4. Return populated object
        return new DetectedData(
                key,
                value,
                location,
                type,
                riskLevel,
                recommendation,
                false // Assuming unencrypted since we could read it
        );
    }

    private String evaluateRisk(String type) {
        switch (type) {
            case "EMAIL":
            case "PHONE_NUMBER":
                return "MEDIUM";
            case "JWT_TOKEN":
            case "API_KEY/TOKEN":
            case "TOKEN":
            case "API_KEY":
            case "PASSWORD":
            case "HEALTH_DATA":
                return "HIGH";
            case "UNKNOWN":
            default:
                return "LOW";
        }
    }
}
