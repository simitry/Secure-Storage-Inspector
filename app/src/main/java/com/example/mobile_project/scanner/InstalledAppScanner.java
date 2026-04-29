package com.example.mobile_project.scanner;

import android.Manifest;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.ComponentInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import com.example.mobile_project.detector.DataDetector;
import com.example.mobile_project.model.DetectedData;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Scans public metadata and readable APK resources for an installed app.
 */
public class InstalledAppScanner implements Scanner {
    private static final long MAX_ENTRY_SIZE = 100 * 1024;
    private static final int MAX_APK_ENTRIES = 250;
    private static final int MAX_LINES_PER_ENTRY = 200;

    private static final Set<String> SENSITIVE_PERMISSIONS = new HashSet<>(Arrays.asList(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.CAMERA,
            Manifest.permission.GET_ACCOUNTS,
            Manifest.permission.READ_CALENDAR,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.READ_PHONE_NUMBERS,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_SMS,
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.SEND_SMS,
            Manifest.permission.WRITE_CALENDAR,
            Manifest.permission.WRITE_CALL_LOG,
            Manifest.permission.WRITE_CONTACTS,
            "android.permission.READ_MEDIA_AUDIO",
            "android.permission.READ_MEDIA_IMAGES",
            "android.permission.READ_MEDIA_VIDEO",
            "android.permission.POST_NOTIFICATIONS"
    ));

    private final Context context;
    private final String packageName;
    private final DataDetector detector;

    public InstalledAppScanner(Context context, String packageName) {
        this.context = context.getApplicationContext();
        this.packageName = packageName;
        this.detector = new DataDetector();
    }

    @Override
    public List<DetectedData> scan() {
        List<DetectedData> results = new ArrayList<>();
        PackageManager pm = context.getPackageManager();

        try {
            ApplicationInfo appInfo = pm.getApplicationInfo(packageName, 0);
            String appLabel = String.valueOf(pm.getApplicationLabel(appInfo));
            String targetLabel = appLabel + " (" + packageName + ")";

            scanApplicationFlags(appInfo, targetLabel, results);

            PackageInfo packageInfo = pm.getPackageInfo(packageName,
                    PackageManager.GET_ACTIVITIES
                            | PackageManager.GET_SERVICES
                            | PackageManager.GET_RECEIVERS
                            | PackageManager.GET_PROVIDERS
                            | PackageManager.GET_PERMISSIONS);

            scanRequestedPermissions(packageInfo, targetLabel, results);
            scanExportedComponents(packageInfo.activities, "Activity", targetLabel, results);
            scanExportedComponents(packageInfo.services, "Service", targetLabel, results);
            scanExportedComponents(packageInfo.receivers, "Receiver", targetLabel, results);
            scanExportedComponents(packageInfo.providers, "Provider", targetLabel, results);
            scanApkTextResources(appInfo.sourceDir, targetLabel, results);
        } catch (PackageManager.NameNotFoundException e) {
            results.add(new DetectedData(
                    "Package lookup failed",
                    packageName,
                    "Installed app scanner",
                    "PACKAGE_METADATA",
                    "LOW",
                    "The selected app could not be found. Refresh the installed app list and try again.",
                    false
            ));
        }

        return results;
    }

    private void scanApplicationFlags(ApplicationInfo appInfo, String targetLabel,
            List<DetectedData> results) {
        if ((appInfo.flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
            results.add(new DetectedData(
                    "android:debuggable",
                    "true",
                    targetLabel + " manifest",
                    "MANIFEST_CONFIG",
                    "HIGH",
                    "Release builds should set android:debuggable=\"false\".",
                    false
            ));
        }

        if ((appInfo.flags & ApplicationInfo.FLAG_ALLOW_BACKUP) != 0) {
            results.add(new DetectedData(
                    "android:allowBackup",
                    "true",
                    targetLabel + " manifest",
                    "MANIFEST_CONFIG",
                    "HIGH",
                    "Set android:allowBackup=\"false\" when app data should not be recoverable from backups.",
                    false
            ));
        }
    }

    private void scanRequestedPermissions(PackageInfo packageInfo, String targetLabel,
            List<DetectedData> results) {
        if (packageInfo.requestedPermissions == null) {
            return;
        }

        for (String permission : packageInfo.requestedPermissions) {
            if (SENSITIVE_PERMISSIONS.contains(permission)) {
                results.add(new DetectedData(
                        "Requested permission",
                        permission,
                        targetLabel + " manifest",
                        "PERMISSION",
                        "MEDIUM",
                        "Review whether this sensitive permission is required and requested only when needed.",
                        false
                ));
            }
        }
    }

    private void scanExportedComponents(ComponentInfo[] components, String componentType,
            String targetLabel, List<DetectedData> results) {
        if (components == null) {
            return;
        }

        for (ComponentInfo component : components) {
            if (component.exported) {
                results.add(new DetectedData(
                        "Exported " + componentType,
                        component.name,
                        targetLabel + " manifest",
                        "MANIFEST_COMPONENT",
                        "MEDIUM",
                        "Ensure exported components are intentional and protected with permissions where appropriate.",
                        false
                ));
            }
        }
    }

    private void scanApkTextResources(String apkPath, String targetLabel, List<DetectedData> results) {
        if (apkPath == null || apkPath.isEmpty()) {
            return;
        }

        try (ZipFile zipFile = new ZipFile(apkPath)) {
            Enumeration<? extends ZipEntry> entries = zipFile.entries();
            int scannedEntries = 0;

            while (entries.hasMoreElements() && scannedEntries < MAX_APK_ENTRIES) {
                ZipEntry entry = entries.nextElement();
                if (entry.isDirectory() || !isTextLikeEntry(entry.getName())) {
                    continue;
                }

                long size = entry.getSize();
                if (size > MAX_ENTRY_SIZE) {
                    continue;
                }

                scanApkEntry(zipFile, entry, targetLabel, results);
                scannedEntries++;
            }
        } catch (IOException ignored) {
            // Some APK paths may be inaccessible on specific devices or Android builds.
        }
    }

    private void scanApkEntry(ZipFile zipFile, ZipEntry entry, String targetLabel,
            List<DetectedData> results) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                zipFile.getInputStream(entry), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null && lineNumber <= MAX_LINES_PER_ENTRY) {
                DetectedData finding = detector.detect(
                        entry.getName() + " (Line " + lineNumber + ")",
                        line.trim(),
                        targetLabel + " APK: " + entry.getName()
                );

                if (!"UNKNOWN".equals(finding.getType())) {
                    results.add(finding);
                }
                lineNumber++;
            }
        }
    }

    private boolean isTextLikeEntry(String name) {
        String lowerName = name.toLowerCase(Locale.US);
        return lowerName.endsWith(".json")
                || lowerName.endsWith(".xml")
                || lowerName.endsWith(".txt")
                || lowerName.endsWith(".properties")
                || lowerName.endsWith(".html")
                || lowerName.endsWith(".htm")
                || lowerName.endsWith(".js")
                || lowerName.endsWith(".css")
                || lowerName.endsWith(".csv");
    }
}
