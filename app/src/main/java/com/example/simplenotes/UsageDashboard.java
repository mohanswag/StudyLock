
package com.example.simplenotes;

import android.app.Activity;
import android.app.AppOpsManager;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Process;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UsageDashboard {

    private final Activity activity;
    private final LinearLayout card;
    private final LinearLayout results;
    private final TextView summary;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private boolean showAll = false;
    private List<AppUsage> currentData = new ArrayList<>();
    private int requestNumber = 0;

    private final int primaryColor;
    private final int secondaryColor;

    private static class AppUsage {
        String packageName;
        String appName;
        long screenTime;
        int opens;

        AppUsage(String pkg) {
            packageName = pkg;
            appName = pkg;
        }
    }

    public UsageDashboard(Activity activity, LinearLayout home) {
        this.activity = activity;

        boolean dark =
                (activity.getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK)
                        == Configuration.UI_MODE_NIGHT_YES;

        primaryColor = dark ? Color.WHITE : 0xFF211B35;
        secondaryColor = dark ? 0xFFBCC3D6 : 0xFF716B83;

        card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(18), dp(18), dp(18));

        GradientDrawable background = new GradientDrawable();
        background.setColor(dark ? 0xFF222B42 : Color.WHITE);
        background.setCornerRadius(dp(22));
        card.setBackground(background);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(-1, -2);
        cardParams.setMargins(0, dp(18), 0, dp(12));

        TextView heading = label(
                "Usage Intelligence", 21, primaryColor, true
        );
        card.addView(heading);

        summary = label(
                "Checking Usage Access...",
                13, secondaryColor, false
        );
        card.addView(summary);

        results = new LinearLayout(activity);
        results.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams listParams =
                new LinearLayout.LayoutParams(-1, -2);
        listParams.topMargin = dp(12);

        card.addView(results, listParams);

        // Place after the original hero card.
        home.addView(
                card,
                Math.min(2, home.getChildCount()),
                cardParams
        );
    }

    private int dp(float value) {
        return Math.round(
                value * activity.getResources()
                        .getDisplayMetrics().density
        );
    }

    private TextView label(
            String text, int size, int color, boolean bold
    ) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextSize(size);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(null, Typeface.BOLD);
        return tv;
    }

    private boolean hasUsagePermission() {
        AppOpsManager manager =
                (AppOpsManager) activity.getSystemService(
                        Context.APP_OPS_SERVICE
                );

        if (manager == null) return false;

        int mode = manager.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                activity.getPackageName()
        );

        return mode == AppOpsManager.MODE_ALLOWED;
    }

    public void refresh() {
        if (!hasUsagePermission()) {
            results.removeAllViews();

            summary.setText(
                    "Enable Usage Access to view your screen time."
            );

            Button button = new Button(activity);
            button.setText("Grant Usage Access");
            button.setAllCaps(false);

            button.setOnClickListener(v -> {
                try {
                    activity.startActivity(
                            new Intent(
                                    Settings.ACTION_USAGE_ACCESS_SETTINGS
                            )
                    );
                } catch (Exception e) {
                    summary.setText(
                            "Open Settings and allow Usage Access for StudyLock."
                    );
                }
            });

            results.addView(button);
            return;
        }

        int thisRequest = ++requestNumber;
        summary.setText("Loading usage records...");

        executor.execute(() -> {
            List<AppUsage> data = loadUsage();

            activity.runOnUiThread(() -> {
                if (!activity.isFinishing()
                        && !activity.isDestroyed()
                        && thisRequest == requestNumber) {
                    currentData = data;
                    render();
                }
            });
        });
    }

    private List<AppUsage> loadUsage() {
        List<AppUsage> list = new ArrayList<>();

        try {
            UsageStatsManager manager =
                    (UsageStatsManager) activity.getSystemService(
                            Context.USAGE_STATS_SERVICE
                    );

            if (manager == null) return list;

            Calendar today = Calendar.getInstance();
            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);

            long start = today.getTimeInMillis();
            long end = System.currentTimeMillis();

            Map<String, UsageStats> raw =
                    manager.queryAndAggregateUsageStats(start, end);

            Map<String, AppUsage> grouped = new HashMap<>();

            if (raw != null) {
                for (UsageStats stat : raw.values()) {
                    if (stat == null) continue;

                    long duration =
                            stat.getTotalTimeInForeground();

                    if (duration <= 0) continue;

                    AppUsage item = new AppUsage(
                            stat.getPackageName()
                    );
                    item.screenTime = duration;

                    grouped.put(item.packageName, item);
                }
            }

            UsageEvents events = manager.queryEvents(start, end);

            if (events != null) {
                UsageEvents.Event event =
                        new UsageEvents.Event();

                String lastPackage = "";

                while (events.hasNextEvent()) {
                    events.getNextEvent(event);

                    if (event.getEventType()
                            != UsageEvents.Event.ACTIVITY_RESUMED) {
                        continue;
                    }

                    String pkg = event.getPackageName();

                    if (pkg == null || pkg.equals(lastPackage)) {
                        continue;
                    }

                    AppUsage item = grouped.get(pkg);
                    if (item != null) {
                        item.opens++;
                    }

                    lastPackage = pkg;
                }
            }

            for (AppUsage item : grouped.values()) {
                // Exclude StudyLock from this ranking.
                if (item.packageName.equals(
                        activity.getPackageName()
                )) {
                    continue;
                }

                try {
                    item.appName =
                            activity.getPackageManager()
                                    .getApplicationLabel(
                                            activity.getPackageManager()
                                                    .getApplicationInfo(
                                                            item.packageName,
                                                            0
                                                    )
                                    ).toString();
                } catch (Exception ignored) {
                    // Show package name when Android hides the app label.
                }

                list.add(item);
            }

            Collections.sort(
                    list,
                    (a, b) -> Long.compare(
                            b.screenTime, a.screenTime
                    )
            );

        } catch (Exception ignored) {
        }

        return list;
    }

    private String formatTime(long ms) {
        long minutes = ms / 60000;
        long hours = minutes / 60;

        if (hours > 0) {
            return hours + "h " + (minutes % 60) + "m";
        }

        if (minutes > 0) return minutes + "m";

        return "Under 1m";
    }

    private void render() {
        results.removeAllViews();

        if (currentData.isEmpty()) {
            summary.setText(
                    "No usage information available for today."
            );
            return;
        }

        summary.setText(
                "Apps ranked from highest screen time to lowest"
        );

        int limit = showAll
                ? currentData.size()
                : Math.min(3, currentData.size());

        long max = Math.max(
                1, currentData.get(0).screenTime
        );

        for (int i = 0; i < limit; i++) {
            AppUsage app = currentData.get(i);

            LinearLayout entry = new LinearLayout(activity);
            entry.setOrientation(LinearLayout.VERTICAL);

            LinearLayout.LayoutParams entryParams =
                    new LinearLayout.LayoutParams(-1, -2);
            entryParams.topMargin = dp(14);

            entry.addView(label(
                    (i + 1) + ". " + app.appName,
                    15,
                    primaryColor,
                    true
            ));

            entry.addView(label(
                    formatTime(app.screenTime)
                            + "  •  "
                            + app.opens
                            + " estimated opens",
                    12,
                    secondaryColor,
                    false
            ));

            ProgressBar progress = new ProgressBar(
                    activity,
                    null,
                    android.R.attr.progressBarStyleHorizontal
            );

            progress.setMax(1000);
            progress.setProgress(
                    (int) Math.min(
                            1000,
                            app.screenTime * 1000.0 / max
                    )
            );

            progress.setProgressTintList(
                    ColorStateList.valueOf(0xFFA88CFA)
            );

            progress.setProgressBackgroundTintList(
                    ColorStateList.valueOf(0xFF444A60)
            );

            LinearLayout.LayoutParams barParams =
                    new LinearLayout.LayoutParams(-1, dp(7));
            barParams.topMargin = dp(8);

            entry.addView(progress, barParams);
            results.addView(entry, entryParams);
        }

        if (currentData.size() > 3) {
            Button explore = new Button(activity);
            explore.setAllCaps(false);
            explore.setText(
                    showAll
                            ? "Show Top 3"
                            : "Explore All Apps"
            );

            explore.setOnClickListener(v -> {
                showAll = !showAll;
                render();
            });

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(-1, -2);
            params.topMargin = dp(12);

            results.addView(explore, params);
        }
    }

    public void release() {
        requestNumber++;
        executor.shutdownNow();
    }
}
