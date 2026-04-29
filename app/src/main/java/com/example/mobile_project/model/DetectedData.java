package com.example.mobile_project.model;

/**
 * Data model representing a sensitive piece of data found during the scan.
 */
public class DetectedData {
    private String key;
    private String value;
    private String location;     // e.g., SharedPreferences, DB, File
    private String type;         // EMAIL, TOKEN, API_KEY, UNKNOWN
    private String riskLevel;    // LOW, MEDIUM, HIGH
    private String recommendation;
    private boolean isEncrypted;

    public DetectedData(String key, String value, String location, String type, String riskLevel, String recommendation, boolean isEncrypted) {
        this.key = key;
        this.value = value;
        this.location = location;
        this.type = type;
        this.riskLevel = riskLevel;
        this.recommendation = recommendation;
        this.isEncrypted = isEncrypted;
    }

    // Getters
    public String getKey() { return key; }
    public String getValue() { return value; }
    public String getLocation() { return location; }
    public String getType() { return type; }
    public String getRiskLevel() { return riskLevel; }
    public String getRecommendation() { return recommendation; }
    public boolean isEncrypted() { return isEncrypted; }

    // Setters
    public void setKey(String key) { this.key = key; }
    public void setValue(String value) { this.value = value; }
    public void setLocation(String location) { this.location = location; }
    public void setType(String type) { this.type = type; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }
    public void setEncrypted(boolean encrypted) { isEncrypted = encrypted; }

    @Override
    public String toString() {
        return "DetectedData{" +
                "key='" + key + '\'' +
                ", type='" + type + '\'' +
                ", riskLevel='" + riskLevel + '\'' +
                ", location='" + location + '\'' +
                '}';
    }
}
