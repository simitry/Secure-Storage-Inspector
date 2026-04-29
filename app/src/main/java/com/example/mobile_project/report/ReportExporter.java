package com.example.mobile_project.report;

import android.content.Context;
import android.os.Environment;
import com.example.mobile_project.model.DetectedData;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class ReportExporter {
    private static final String DATE_PATTERN = "yyyy-MM-dd'T'HH:mm:ssZ";
    private static final String FILE_PATTERN = "yyyyMMdd_HHmmss";

    public File export(Context context, List<DetectedData> findings, int score, String status)
            throws IOException, JSONException {
        File directory = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
        if (directory == null) {
            directory = context.getFilesDir();
        }
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IOException("Unable to create report directory.");
        }

        String timestamp = new SimpleDateFormat(FILE_PATTERN, Locale.US).format(new Date());
        File reportFile = new File(directory, "security_report_" + timestamp + ".json");

        try (FileWriter writer = new FileWriter(reportFile)) {
            writer.write(buildReport(findings, score, status).toString(2));
        }

        return reportFile;
    }

    private JSONObject buildReport(List<DetectedData> findings, int score, String status)
            throws JSONException {
        JSONObject report = new JSONObject();
        report.put("generatedAt", new SimpleDateFormat(DATE_PATTERN, Locale.US).format(new Date()));
        report.put("securityScore", score);
        report.put("status", status);
        report.put("summary", buildSummary(findings));
        report.put("remediationPlan", buildRemediationPlan(findings));
        report.put("findings", buildFindings(findings));
        return report;
    }

    private JSONObject buildSummary(List<DetectedData> findings) throws JSONException {
        JSONObject summary = new JSONObject();
        int high = 0;
        int medium = 0;
        int low = 0;

        for (DetectedData finding : findings) {
            switch (finding.getRiskLevel()) {
                case "HIGH":
                    high++;
                    break;
                case "MEDIUM":
                    medium++;
                    break;
                case "LOW":
                    low++;
                    break;
                default:
                    break;
            }
        }

        summary.put("totalFindings", findings.size());
        summary.put("highRisk", high);
        summary.put("mediumRisk", medium);
        summary.put("lowRisk", low);
        return summary;
    }

    private JSONArray buildRemediationPlan(List<DetectedData> findings) {
        JSONArray plan = new JSONArray();
        Set<String> seen = new LinkedHashSet<>();

        addRecommendationsForRisk(plan, seen, findings, "HIGH");
        addRecommendationsForRisk(plan, seen, findings, "MEDIUM");
        addRecommendationsForRisk(plan, seen, findings, "LOW");

        return plan;
    }

    private void addRecommendationsForRisk(JSONArray plan, Set<String> seen,
            List<DetectedData> findings, String riskLevel) {
        for (DetectedData finding : findings) {
            String recommendation = finding.getRecommendation();
            if (riskLevel.equals(finding.getRiskLevel())
                    && recommendation != null
                    && !"No action required.".equals(recommendation)
                    && seen.add(recommendation)) {
                JSONObject item = new JSONObject();
                try {
                    item.put("priority", riskLevel);
                    item.put("action", recommendation);
                    item.put("source", finding.getLocation());
                    plan.put(item);
                } catch (JSONException ignored) {
                    // JSONObject should only fail on invalid numbers, which are not used here.
                }
            }
        }
    }

    private JSONArray buildFindings(List<DetectedData> findings) throws JSONException {
        JSONArray array = new JSONArray();

        for (DetectedData finding : findings) {
            JSONObject item = new JSONObject();
            item.put("key", finding.getKey());
            item.put("maskedValue", maskValue(finding.getValue()));
            item.put("location", finding.getLocation());
            item.put("type", finding.getType());
            item.put("riskLevel", finding.getRiskLevel());
            item.put("recommendation", finding.getRecommendation());
            array.put(item);
        }

        return array;
    }

    private String maskValue(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        if (value.length() <= 6) {
            return "***";
        }
        return value.substring(0, 3) + "..." + value.substring(value.length() - 3);
    }
}
