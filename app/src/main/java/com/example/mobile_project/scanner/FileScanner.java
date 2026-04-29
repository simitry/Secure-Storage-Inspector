package com.example.mobile_project.scanner;

import android.content.Context;
import com.example.mobile_project.detector.DataDetector;
import com.example.mobile_project.model.DetectedData;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Scans internal storage and cache directories for sensitive data in files.
 */
public class FileScanner implements Scanner {
    private final Context context;
    private final DataDetector detector;
    private static final long MAX_FILE_SIZE = 1024 * 100; // 100KB limit for performance

    public FileScanner(Context context) {
        this.context = context;
        this.detector = new DataDetector();
    }

    @Override
    public List<DetectedData> scan() {
        List<DetectedData> results = new ArrayList<>();
        
        // Scan internal files directory
        scanDirectory(context.getFilesDir(), "Internal Storage", results);
        
        // Scan cache directory
        scanDirectory(context.getCacheDir(), "Cache Directory", results);
        
        return results;
    }

    private void scanDirectory(File directory, String locationLabel, List<DetectedData> results) {
        if (directory == null || !directory.exists()) return;

        File[] files = directory.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isFile()) {
                analyzeFile(file, locationLabel, results);
            }
        }
    }

    private void analyzeFile(File file, String locationLabel, List<DetectedData> results) {
        if (file.length() > MAX_FILE_SIZE) return; // Skip large files

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 1;
            while ((line = br.readLine()) != null) {
                // We treat the whole line as a potential value to check
                DetectedData finding = detector.detect(
                        file.getName() + " (Line " + lineNumber + ")",
                        line.trim(),
                        locationLabel + ": " + file.getName()
                );

                // Only add if something sensitive was actually found
                if (!finding.getType().equals("UNKNOWN")) {
                    results.add(finding);
                }
                lineNumber++;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
