package com.example.mobile_project.classifier;

import java.util.regex.Pattern;

public class RegexClassifier implements Classifier {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "[a-zA-Z0-9\\+\\.\\_\\%\\-\\+]{1,256}" +
            "\\@" +
            "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}" +
            "(" +
            "\\." +
            "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25}" +
            ")+"
    );

    private static final Pattern JWT_PATTERN = Pattern.compile(
            "[A-Za-z0-9-_=]+\\.[A-Za-z0-9-_=]+\\.[A-Za-z0-9-_=]*"
    );

    private static final Pattern API_KEY_PATTERN = Pattern.compile(
            "(?i)(sk_(test|live)_[A-Za-z0-9_-]{10,}|api[_-]?key\\s*[:=]\\s*[A-Za-z0-9._-]{12,}|token\\s*[:=]\\s*[A-Za-z0-9._-]{12,}|[A-Za-z0-9_-]{24,})"
    );

    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "(?i)(password|passwd|pwd|secret)\\s*[:=]\\s*\\S+"
    );

    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "(\\+?\\d[\\d\\s().-]{7,}\\d)"
    );

    private static final Pattern HEALTH_PATTERN = Pattern.compile(
            "(?i)\\b(patient|diagnosis|medical|health|blood[_\\s-]?type|prescription|allergy|treatment)\\b"
    );

    @Override
    public String classify(String value) {
        if (value == null || value.isEmpty()) return "UNKNOWN";

        if (PASSWORD_PATTERN.matcher(value).find()) {
            return "PASSWORD";
        }
        
        if (JWT_PATTERN.matcher(value).find()) {
            return "JWT_TOKEN";
        }

        if (API_KEY_PATTERN.matcher(value).find()) {
            return "API_KEY/TOKEN";
        }

        if (EMAIL_PATTERN.matcher(value).find()) {
            return "EMAIL";
        }

        if (PHONE_PATTERN.matcher(value).find()) {
            return "PHONE_NUMBER";
        }

        if (HEALTH_PATTERN.matcher(value).find()) {
            return "HEALTH_DATA";
        }

        return "UNKNOWN";
    }
}
