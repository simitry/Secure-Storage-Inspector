package com.example.mobile_project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mobile_project.model.DetectedData;
import com.example.mobile_project.report.ReportExporter;
import com.example.mobile_project.scanner.FileScanner;
import com.example.mobile_project.scanner.InstalledAppScanner;
import com.example.mobile_project.scanner.ManifestAnalyzer;
import com.example.mobile_project.scanner.SecurityScoreCalculator;
import com.example.mobile_project.scanner.SharedPrefsScanner;
import com.example.mobile_project.ui.DetectedDataAdapter;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private DetectedDataAdapter adapter;
    private ProgressBar progressBar;
    private TextView tvEmptyState;
    private TextView tvScoreValue, tvScoreStatus;
    private TextView tvScanTarget;
    private Button btnScan, btnScanOtherApp, btnExport;
    private SecurityScoreCalculator scoreCalculator;
    private final ReportExporter reportExporter = new ReportExporter();
    private List<DetectedData> latestResults = new ArrayList<>();
    private int latestScore = -1;
    private String latestStatus = "Not Scanned";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        scoreCalculator = new SecurityScoreCalculator();

        // Initialize UI
        recyclerView = findViewById(R.id.recycler_view);
        progressBar = findViewById(R.id.progress_bar);
        tvEmptyState = findViewById(R.id.tv_empty_state);
        btnScan = findViewById(R.id.btn_scan);
        btnScanOtherApp = findViewById(R.id.btn_scan_other_app);
        btnExport = findViewById(R.id.btn_export);
        tvScoreValue = findViewById(R.id.tv_score_value);
        tvScoreStatus = findViewById(R.id.tv_score_status);
        tvScanTarget = findViewById(R.id.tv_scan_target);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DetectedDataAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        // Inject vulnerable data for demo
        createDummyVulnerabilities();

        btnScan.setOnClickListener(v -> performDeepScan());
        btnScanOtherApp.setOnClickListener(v -> showInstalledAppPicker());
        btnExport.setOnClickListener(v -> exportLatestReport());
    }

    private void performDeepScan() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmptyState.setVisibility(View.GONE);
        btnScan.setEnabled(false);
        btnScanOtherApp.setEnabled(false);
        btnExport.setEnabled(false);
        tvScanTarget.setText("Target: This app");

        new Thread(() -> {
            List<DetectedData> allResults = new ArrayList<>();

            // 1. Scan SharedPreferences
            SharedPrefsScanner prefsScanner = new SharedPrefsScanner(this);
            allResults.addAll(prefsScanner.scan());

            // 2. Scan Internal Files & Cache
            FileScanner fileScanner = new FileScanner(this);
            allResults.addAll(fileScanner.scan());

            // 3. Analyze Manifest
            ManifestAnalyzer manifestAnalyzer = new ManifestAnalyzer(this);
            allResults.addAll(manifestAnalyzer.scan());

            // Calculate Score
            int score = scoreCalculator.calculateScore(allResults);
            String status = scoreCalculator.getScoreLabel(score);
            String color = scoreCalculator.getScoreColor(score);

            runOnUiThread(() -> {
                progressBar.setVisibility(View.GONE);
                btnScan.setEnabled(true);
                btnScanOtherApp.setEnabled(true);
                btnExport.setEnabled(true);
                latestResults = allResults;
                latestScore = score;
                latestStatus = status;

                // Update Score UI
                tvScoreValue.setText(String.valueOf(score));
                tvScoreValue.setTextColor(Color.parseColor(color));
                tvScoreStatus.setText(status);
                tvScoreStatus.setTextColor(Color.parseColor(color));

                if (allResults.isEmpty()) {
                    tvEmptyState.setVisibility(View.VISIBLE);
                    adapter.updateData(new ArrayList<>());
                } else {
                    adapter.updateData(allResults);
                }
            });
        }).start();
    }

    private void showInstalledAppPicker() {
        List<AppTarget> apps = loadInstalledApps();
        if (apps.isEmpty()) {
            Toast.makeText(this, "No installed apps were available to scan.", Toast.LENGTH_SHORT).show();
            return;
        }

        CharSequence[] labels = new CharSequence[apps.size()];
        for (int i = 0; i < apps.size(); i++) {
            labels[i] = apps.get(i).label + "\n" + apps.get(i).packageName;
        }

        new AlertDialog.Builder(this)
                .setTitle("Choose app to scan")
                .setItems(labels, (dialog, which) -> performInstalledAppScan(apps.get(which)))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private List<AppTarget> loadInstalledApps() {
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> installedApps = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        List<AppTarget> apps = new ArrayList<>();

        for (ApplicationInfo appInfo : installedApps) {
            String packageName = appInfo.packageName;
            if (getPackageName().equals(packageName)) {
                continue;
            }

            String label = String.valueOf(pm.getApplicationLabel(appInfo));
            apps.add(new AppTarget(label, packageName));
        }

        Collections.sort(apps, (first, second) -> first.label.compareToIgnoreCase(second.label));
        return apps;
    }

    private void performInstalledAppScan(AppTarget target) {
        progressBar.setVisibility(View.VISIBLE);
        tvEmptyState.setVisibility(View.GONE);
        btnScan.setEnabled(false);
        btnScanOtherApp.setEnabled(false);
        btnExport.setEnabled(false);
        tvScanTarget.setText("Target: " + target.label + " (" + target.packageName + ")");

        new Thread(() -> {
            InstalledAppScanner scanner = new InstalledAppScanner(this, target.packageName);
            List<DetectedData> allResults = scanner.scan();

            int score = scoreCalculator.calculateScore(allResults);
            String status = scoreCalculator.getScoreLabel(score);
            String color = scoreCalculator.getScoreColor(score);

            runOnUiThread(() -> {
                progressBar.setVisibility(View.GONE);
                btnScan.setEnabled(true);
                btnScanOtherApp.setEnabled(true);
                btnExport.setEnabled(true);
                latestResults = allResults;
                latestScore = score;
                latestStatus = status;

                tvScoreValue.setText(String.valueOf(score));
                tvScoreValue.setTextColor(Color.parseColor(color));
                tvScoreStatus.setText(status);
                tvScoreStatus.setTextColor(Color.parseColor(color));

                if (allResults.isEmpty()) {
                    tvEmptyState.setText("No public issues found for " + target.label + ".");
                    tvEmptyState.setVisibility(View.VISIBLE);
                    adapter.updateData(new ArrayList<>());
                } else {
                    tvEmptyState.setVisibility(View.GONE);
                    adapter.updateData(allResults);
                }
            });
        }).start();
    }

    private void exportLatestReport() {
        if (latestScore < 0) {
            Toast.makeText(this, "Run a scan before exporting.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            File reportFile = reportExporter.export(this, latestResults, latestScore, latestStatus);
            shareReport(reportFile);
        } catch (Exception e) {
            Toast.makeText(this, "Export failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void shareReport(File reportFile) {
        Uri reportUri = FileProvider.getUriForFile(
                this,
                getPackageName() + ".fileprovider",
                reportFile
        );

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("application/json");
        shareIntent.putExtra(Intent.EXTRA_STREAM, reportUri);
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Secure Storage Inspector Report");
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        startActivity(Intent.createChooser(shareIntent, "Export security report"));
    }

    private void createDummyVulnerabilities() {
        // Create insecure SharedPrefs
        SharedPreferences prefs = getSharedPreferences("DebugPrefs", MODE_PRIVATE);
        prefs.edit().putString("api_key", "fake_example_token_12345").apply();

        // Create an insecure file in internal storage
        try {
            java.io.FileOutputStream fos = openFileOutput("config.txt", MODE_PRIVATE);
            fos.write("user_email=admin@internal.com\npassword=12345".getBytes());
            fos.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private static class AppTarget {
        final String label;
        final String packageName;

        AppTarget(String label, String packageName) {
            this.label = label;
            this.packageName = packageName;
        }
    }
}
