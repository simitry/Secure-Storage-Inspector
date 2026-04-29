package com.example.mobile_project.scanner;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.mobile_project.detector.DataDetector;
import com.example.mobile_project.model.DetectedData;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Scanner implementation for SharedPreferences.
 * It integrates the DataDetector to process findings as they are scanned.
 */
public class SharedPrefsScanner implements Scanner {
    private final Context context;
    private final DataDetector detector;

    public SharedPrefsScanner(Context context) {
        this.context = context;
        this.detector = new DataDetector(); // Integration of the detection engine
    }

    @Override
    public List<DetectedData> scan() {
        List<DetectedData> results = new ArrayList<>();
        
        // Path to shared_prefs directory
        File prefsDir = new File(context.getApplicationInfo().dataDir, "shared_prefs");
        
        if (prefsDir.exists() && prefsDir.isDirectory()) {
            String[] list = prefsDir.list();
            if (list != null) {
                for (String fileName : list) {
                    if (fileName.endsWith(".xml")) {
                        // Remove .xml extension to get the pref name
                        String prefName = fileName.substring(0, fileName.length() - 4);
                        extractDataFromPrefs(prefName, results);
                    }
                }
            }
        }
        
        return results;
    }

    private void extractDataFromPrefs(String prefName, List<DetectedData> results) {
        SharedPreferences prefs = context.getSharedPreferences(prefName, Context.MODE_PRIVATE);
        Map<String, ?> allEntries = prefs.getAll();

        for (Map.Entry<String, ?> entry : allEntries.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            String stringValue = (value != null) ? value.toString() : "null";

            // Process each raw entry through the detector
            DetectedData finding = detector.detect(
                    key, 
                    stringValue, 
                    "SharedPreferences: " + prefName
            );
            
            if (!finding.getType().equals("UNKNOWN")) {
                results.add(finding);
            }
        }
    }
}
