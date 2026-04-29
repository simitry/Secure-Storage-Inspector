package com.example.mobile_project.recommendation;

/**
 * Provides security recommendations based on the type of sensitive data detected.
 */
public class RecommendationEngine {

    public String getRecommendation(String type) {
        if (type == null) return "No action required.";

        switch (type) {
            case "EMAIL":
                return "Avoid storing emails in plain text. Use EncryptedSharedPreferences.";
            case "JWT_TOKEN":
            case "TOKEN":
                return "Store tokens securely using Android Keystore.";
            case "API_KEY":
            case "API_KEY/TOKEN":
                return "Do not store API keys in SharedPreferences. Consider using a backend or native obfuscation.";
            case "PASSWORD":
                return "Never store passwords in plain text. Store only salted password hashes on a trusted backend.";
            case "PHONE_NUMBER":
                return "Treat phone numbers as personal data. Encrypt them at rest and keep retention minimal.";
            case "HEALTH_DATA":
                return "Health data is highly sensitive. Encrypt it with Keystore-backed keys and limit local retention.";
            case "MANIFEST_CONFIG":
                return "Disable risky manifest settings such as backups unless they are explicitly required.";
            case "MANIFEST_COMPONENT":
                return "Protect exported components with permissions or set android:exported=\"false\" when possible.";
            case "UNKNOWN":
            default:
                return "No action required.";
        }
    }
}
