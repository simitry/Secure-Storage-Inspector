package com.example.mobile_project.scanner;

import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import com.example.mobile_project.model.DetectedData;
import java.util.ArrayList;
import java.util.List;

/**
 * Analyzes the AndroidManifest.xml configuration for security flaws.
 */
public class ManifestAnalyzer implements Scanner {
    private final Context context;

    public ManifestAnalyzer(Context context) {
        this.context = context;
    }

    @Override
    public List<DetectedData> scan() {
        List<DetectedData> results = new ArrayList<>();
        PackageManager pm = context.getPackageManager();
        String packageName = context.getPackageName();

        try {
            // 1. Check allowBackup
            ApplicationInfo appInfo = pm.getApplicationInfo(packageName, 0);
            boolean allowBackup = (appInfo.flags & ApplicationInfo.FLAG_ALLOW_BACKUP) != 0;
            
            if (allowBackup) {
                results.add(new DetectedData(
                        "android:allowBackup",
                        "true",
                        "AndroidManifest.xml",
                        "MANIFEST_CONFIG",
                        "HIGH",
                        "Set android:allowBackup=\"false\" to prevent data extraction via adb backup.",
                        false
                ));
            }

            // 2. Check for exported components
            PackageInfo packageInfo = pm.getPackageInfo(packageName, 
                    PackageManager.GET_ACTIVITIES | PackageManager.GET_SERVICES | PackageManager.GET_RECEIVERS);

            checkExported(packageInfo.activities, "Activity", results);
            checkExported(packageInfo.services, "Service", results);
            checkExported(packageInfo.receivers, "Receiver", results);

        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }

        return results;
    }

    private void checkExported(android.content.pm.ComponentInfo[] components, String type, List<DetectedData> results) {
        if (components == null) return;
        for (android.content.pm.ComponentInfo component : components) {
            if (component.exported) {
                results.add(new DetectedData(
                        "Exported " + type,
                        component.name,
                        "AndroidManifest.xml",
                        "MANIFEST_COMPONENT",
                        "MEDIUM",
                        "Component is exported. Ensure it is protected by permissions or set exported=\"false\".",
                        false
                ));
            }
        }
    }
}
