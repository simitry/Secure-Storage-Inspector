package com.example.mobile_project.scanner;

import com.example.mobile_project.model.DetectedData;
import java.util.List;

/**
 * Calculates a global security score based on detected vulnerabilities.
 */
public class SecurityScoreCalculator {

    public int calculateScore(List<DetectedData> dataList) {
        int score = 100;
        
        for (DetectedData data : dataList) {
            switch (data.getRiskLevel()) {
                case "HIGH":
                    score -= 20;
                    break;
                case "MEDIUM":
                    score -= 10;
                    break;
                case "LOW":
                    score -= 2;
                    break;
            }
        }
        
        return Math.max(0, score);
    }

    public String getScoreLabel(int score) {
        if (score < 50) return "Critical";
        if (score < 80) return "Moderate";
        return "Secure";
    }

    public String getScoreColor(int score) {
        if (score < 50) return "#FF0000"; // Red
        if (score < 80) return "#FFA500"; // Orange
        return "#008000"; // Green
    }
}
