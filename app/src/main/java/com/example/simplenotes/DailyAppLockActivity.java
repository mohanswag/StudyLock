package com.example.simplenotes;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class DailyAppLockActivity extends AppCompatActivity {

    private static final int PURPLE = Color.rgb(106, 79, 179);
    private static final int DARK = Color.rgb(35, 35, 45);
    private static final int GRAY = Color.rgb(120, 120, 130);
    private static final int BG = Color.rgb(246, 247, 251);

    private final Map<String, LockTime> selectedApps =
            new HashMap<>();

    private final List<AppEntry> installedApps =
            new ArrayList<>();

    private SharedPreferences preferences;
    private PackageManager pm;

    private LinearLayout appContainer;
    private TextView countText;
    private TextView statusText;
    private TextView allFilter;
    private TextView selectedFilter;
    private EditText searchInput;
    private Button applyButton;

    private boolean selectedOnly = false;
    private boolean planSaved = false;

    private static class LockTime {

        int start;
        int end;

        LockTime(int start, int end) {
            this.start = start;
            this.end = end;
        }
    }

    private static class AppEntry {

        String name;
        String packageName;

        AppEntry(String name, String packageName) {
            this.name = name;
            this.packageName = packageName;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        pm = getPackageManager();

        preferences = getSharedPreferences(
                "daily_app_lock",
                MODE_PRIVATE
        );

        loadPlan();
        loadInstalledApps();
        buildScreen();
        refreshScreen();
    }

    private String today() {

        return new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
        ).format(Calendar.getInstance().getTime());
    }

    private int dp(float value) {

        return (int) (
                value *
                        getResources().getDisplayMetrics().density
                        + 0.5f
        );
    }

    private GradientDrawable background(
            int color,
            int radius
    ) {

        GradientDrawable drawable =
                new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }

    private TextView text(
            String value,
            int size,
            int color,
            boolean bold
    ) {

        TextView view = new TextView(this);

        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);

        if (bold) {
            view.setTypeface(null, Typeface.BOLD);
        }

        return view;
    }

    private LinearLayout vertical() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        return layout;
    }

    private LinearLayout horizontal() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);

        return layout;
    }

    // Load previously saved app restrictions.
    // The old saved_date lock is intentionally no longer used.

    private void loadPlan() {

        selectedApps.clear();

        try {

            JSONArray array = new JSONArray(
                    preferences.getString("apps", "[]")
            );

            for (int i = 0; i < array.length(); i++) {

                JSONObject object = array.getJSONObject(i);

                String pkg = object.getString("pkg");
                int start = object.getInt("start");
                int end = object.getInt("end");

                if (start >= 0 &&
                        start < 1440 &&
                        end >= 0 &&
                        end < 1440 &&
                        start != end) {

                    selectedApps.put(
                            pkg,
                            new LockTime(start, end)
                    );
                }
            }

            planSaved = !selectedApps.isEmpty();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to read saved app plan",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private boolean protectedApp(String pkg) {

        if (pkg.equals(getPackageName())) {
            return true;
        }

        if (pkg.equals("com.android.settings") ||
                pkg.equals("com.android.systemui") ||
                pkg.equals("com.android.phone") ||
                pkg.equals("com.android.dialer") ||
                pkg.equals("com.google.android.dialer") ||
                pkg.equals("com.android.contacts") ||
                pkg.contains("permissioncontroller") ||
                pkg.contains("emergency") ||
                pkg.contains("launcher")) {

            return true;
        }

        Intent home = new Intent(Intent.ACTION_MAIN);
        home.addCategory(Intent.CATEGORY_HOME);

        ResolveInfo homeApp = pm.resolveActivity(
                home,
                0
        );

        return homeApp != null &&
                homeApp.activityInfo != null &&
                pkg.equals(
                        homeApp.activityInfo.packageName
                );
    }

    private void loadInstalledApps() {

        installedApps.clear();

        Intent intent = new Intent(
                Intent.ACTION_MAIN
        );

        intent.addCategory(
                Intent.CATEGORY_LAUNCHER
        );

        List<ResolveInfo> results =
                pm.queryIntentActivities(intent, 0);

        Set<String> seen = new HashSet<>();

        for (ResolveInfo info : results) {

            if (info.activityInfo == null) {
                continue;
            }

            String pkg = info.activityInfo.packageName;

            if (seen.contains(pkg) ||
                    protectedApp(pkg)) {
                continue;
            }

            seen.add(pkg);

            String name =
                    info.loadLabel(pm).toString();

            installedApps.add(
                    new AppEntry(name, pkg)
            );
        }

        Collections.sort(
                installedApps,
                (a, b) ->
                        a.name.compareToIgnoreCase(b.name)
        );
    }

    private void buildScreen() {

        LinearLayout root = vertical();
        root.setBackgroundColor(BG);

        setContentView(root);

        ScrollView scroll = new ScrollView(this);

        root.addView(
                scroll,
                new LinearLayout.LayoutParams(
                        -1,
                        0,
                        1
                )
        );

        LinearLayout content = vertical();

        content.setPadding(
                dp(16),
                dp(16),
                dp(16),
                dp(12)
        );

        scroll.addView(content);

        // Purple header

        LinearLayout header = vertical();

        header.setPadding(
                dp(20),
                dp(22),
                dp(20),
                dp(22)
        );

        header.setBackground(
                background(PURPLE, 22)
        );

        TextView brand = text(
                "STUDYLOCK  •  FOCUS MODE",
                12,
                Color.WHITE,
                true
        );

        header.addView(brand);

        TextView title = text(
                "Choose Apps to Restrict",
                24,
                Color.WHITE,
                true
        );

        title.setPadding(
                0,
                dp(12),
                0,
                dp(8)
        );

        header.addView(title);

        TextView subtitle = text(
                "Choose your distractions and set a daily focus time for each app.",
                14,
                Color.WHITE,
                false
        );

        header.addView(subtitle);
        content.addView(header);

        // Statistics cards

        LinearLayout statistics = horizontal();

        LinearLayout.LayoutParams statsParams =
                new LinearLayout.LayoutParams(-1, -2);

        statsParams.topMargin = dp(14);

        content.addView(statistics, statsParams);

        LinearLayout countCard = vertical();

        countCard.setPadding(
                dp(15),
                dp(15),
                dp(15),
                dp(15)
        );

        countCard.setBackground(
                background(Color.WHITE, 16)
        );

        TextView countLabel = text(
                "SELECTED APPS",
                11,
                PURPLE,
                true
        );

        countText = text(
                "0",
                26,
                DARK,
                true
        );

        countCard.addView(countLabel);
        countCard.addView(countText);

        LinearLayout.LayoutParams half1 =
                new LinearLayout.LayoutParams(
                        0,
                        -2,
                        1
                );

        half1.rightMargin = dp(6);

        statistics.addView(countCard, half1);

        LinearLayout statusCard = vertical();

        statusCard.setPadding(
                dp(15),
                dp(15),
                dp(15),
                dp(15)
        );

        statusCard.setBackground(
                background(Color.WHITE, 16)
        );

        statusCard.addView(
                text(
                        "DAILY PLAN",
                        11,
                        PURPLE,
                        true
                )
        );

        statusText = text(
                "Not saved",
                18,
                DARK,
                true
        );

        statusText.setPadding(
                0,
                dp(7),
                0,
                dp(7)
        );

        statusCard.addView(statusText);

        LinearLayout.LayoutParams half2 =
                new LinearLayout.LayoutParams(
                        0,
                        -2,
                        1
                );

        half2.leftMargin = dp(6);

        statistics.addView(statusCard, half2);

        // Search section

        LinearLayout toolsCard = vertical();

        toolsCard.setPadding(
                dp(15),
                dp(15),
                dp(15),
                dp(15)
        );

        toolsCard.setBackground(
                background(Color.WHITE, 18)
        );

        LinearLayout.LayoutParams toolsParams =
                new LinearLayout.LayoutParams(
                        -1,
                        -2
                );

        toolsParams.topMargin = dp(14);

        content.addView(toolsCard, toolsParams);

        searchInput = new EditText(this);

        searchInput.setSingleLine(true);
        searchInput.setTextSize(15);
        searchInput.setHint("Search installed apps...");
        searchInput.setTextColor(DARK);
        searchInput.setHintTextColor(GRAY);

        searchInput.setPadding(
                dp(14),
                dp(10),
                dp(14),
                dp(10)
        );

        searchInput.setBackground(
                background(
                        Color.rgb(246, 245, 251),
                        12
                )
        );

        toolsCard.addView(
                searchInput,
                new LinearLayout.LayoutParams(
                        -1,
                        dp(52)
                )
        );

        // Filter buttons

        LinearLayout filters = horizontal();

        LinearLayout.LayoutParams filterParams =
                new LinearLayout.LayoutParams(
                        -1,
                        -2
                );

        filterParams.topMargin = dp(14);

        toolsCard.addView(filters, filterParams);

        allFilter = text(
                "All apps",
                14,
                Color.WHITE,
                true
        );

        allFilter.setGravity(Gravity.CENTER);

        allFilter.setPadding(
                dp(17),
                dp(12),
                dp(17),
                dp(12)
        );

        filters.addView(allFilter);

        selectedFilter = text(
                "Selected only",
                14,
                PURPLE,
                true
        );

        selectedFilter.setGravity(Gravity.CENTER);

        selectedFilter.setPadding(
                dp(17),
                dp(12),
                dp(17),
                dp(12)
        );

        LinearLayout.LayoutParams selectedParams =
                new LinearLayout.LayoutParams(
                        -2,
                        -2
                );

        selectedParams.leftMargin = dp(10);

        filters.addView(
                selectedFilter,
                selectedParams
        );

        allFilter.setOnClickListener(v -> {
            selectedOnly = false;
            refreshScreen();
        });

        selectedFilter.setOnClickListener(v -> {
            selectedOnly = true;
            refreshScreen();
        });

        searchInput.addTextChangedListener(
                new TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s,
                            int start,
                            int count,
                            int after
                    ) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s,
                            int start,
                            int before,
                            int count
                    ) {
                        showApps();
                    }

                    @Override
                    public void afterTextChanged(
                            Editable s
                    ) {
                    }
                }
        );

        TextView sectionTitle = text(
                "Your apps",
                20,
                DARK,
                true
        );

        sectionTitle.setPadding(
                dp(2),
                dp(20),
                0,
                dp(8)
        );

        content.addView(sectionTitle);

        TextView instruction = text(
                "Tap an app to choose its daily restriction time.",
                13,
                GRAY,
                false
        );

        content.addView(instruction);

        appContainer = vertical();

        LinearLayout.LayoutParams listParams =
                new LinearLayout.LayoutParams(
                        -1,
                        -2
                );

        listParams.topMargin = dp(12);

        content.addView(
                appContainer,
                listParams
        );

        // Bottom Apply button

        LinearLayout bottom = vertical();

        bottom.setPadding(
                dp(16),
                dp(12),
                dp(16),
                dp(16)
        );

        bottom.setBackgroundColor(Color.WHITE);

        root.addView(bottom);

        applyButton = new Button(this);

        applyButton.setText(
                "Apply Daily Focus Plan"
        );

        applyButton.setAllCaps(false);
        applyButton.setTextSize(16);

        applyButton.setTypeface(
                null,
                Typeface.BOLD
        );

        applyButton.setTextColor(Color.WHITE);
        applyButton.setBackgroundTintList(null);

        applyButton.setBackground(
                background(PURPLE, 16)
        );

        bottom.addView(
                applyButton,
                new LinearLayout.LayoutParams(
                        -1,
                        dp(56)
                )
        );

        applyButton.setOnClickListener(
                v -> confirmSave()
        );
    }

    // Refreshes the complete UI using current selectedApps data.

    private void refreshScreen() {

        countText.setText(
                String.valueOf(selectedApps.size())
        );

        statusText.setText(
                selectedApps.isEmpty()
                        ? "Not saved"
                        : planSaved
                          ? "Saved"
                          : "Unsaved"
        );

        allFilter.setBackground(
                background(
                        selectedOnly
                                ? Color.rgb(241, 237, 251)
                                : PURPLE,
                        50
                )
        );

        allFilter.setTextColor(
                selectedOnly
                        ? PURPLE
                        : Color.WHITE
        );

        selectedFilter.setBackground(
                background(
                        selectedOnly
                                ? PURPLE
                                : Color.rgb(241, 237, 251),
                        50
                )
        );

        selectedFilter.setTextColor(
                selectedOnly
                        ? Color.WHITE
                        : PURPLE
        );

        applyButton.setEnabled(true);
        applyButton.setTextColor(Color.WHITE);
        applyButton.setBackgroundTintList(null);

        applyButton.setText(
                selectedApps.isEmpty()
                        ? "Apply Daily Focus Plan"
                        : planSaved
                          ? "Save Focus Plan Changes"
                          : "Apply Daily Focus Plan"
        );

        applyButton.setBackground(
                background(PURPLE, 16)
        );

        showApps();
    }

    private String formatTime(int minutes) {

        int hour = minutes / 60;
        int minute = minutes % 60;

        int hour12 = hour % 12;

        if (hour12 == 0) {
            hour12 = 12;
        }

        return String.format(
                Locale.US,
                "%d:%02d %s",
                hour12,
                minute,
                hour < 12 ? "AM" : "PM"
        );
    }

    private void showApps() {

        if (appContainer == null ||
                searchInput == null) {
            return;
        }

        appContainer.removeAllViews();

        String query = searchInput.getText()
                .toString()
                .trim()
                .toLowerCase(Locale.ROOT);

        int visible = 0;

        for (AppEntry entry : installedApps) {

            LockTime time = selectedApps.get(
                    entry.packageName
            );

            // Selected-only filter

            if (selectedOnly && time == null) {
                continue;
            }

            // Search filter

            if (!entry.name.toLowerCase(
                    Locale.ROOT
            ).contains(query)) {
                continue;
            }

            visible++;

            LinearLayout card = horizontal();

            card.setPadding(
                    dp(12),
                    dp(13),
                    dp(12),
                    dp(13)
            );

            card.setBackground(
                    background(Color.WHITE, 15)
            );

            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(
                            -1,
                            -2
                    );

            cardParams.bottomMargin = dp(9);

            appContainer.addView(
                    card,
                    cardParams
            );

            // App icon

            ImageView icon = new ImageView(this);

            try {

                icon.setImageDrawable(
                        pm.getApplicationIcon(
                                entry.packageName
                        )
                );

            } catch (Exception ignored) {

                icon.setImageResource(
                        android.R.drawable.sym_def_app_icon
                );
            }

            card.addView(
                    icon,
                    new LinearLayout.LayoutParams(
                            dp(46),
                            dp(46)
                    )
            );

            // App details

            LinearLayout details = vertical();

            LinearLayout.LayoutParams detailParams =
                    new LinearLayout.LayoutParams(
                            0,
                            -2,
                            1
                    );

            detailParams.leftMargin = dp(14);

            card.addView(
                    details,
                    detailParams
            );

            TextView name = text(
                    entry.name,
                    16,
                    DARK,
                    true
            );

            details.addView(name);

            TextView description;

            if (time == null) {

                description = text(
                        "Tap to set blocking time",
                        12,
                        GRAY,
                        false
                );

            } else {

                description = text(
                        "Daily: " +
                                formatTime(time.start) +
                                " - " +
                                formatTime(time.end),
                        12,
                        PURPLE,
                        false
                );
            }

            description.setPadding(
                    0,
                    dp(5),
                    0,
                    0
            );

            details.addView(description);

            // Selection indicator

            TextView indicator = text(
                    time == null ? "+" : "✓",
                    20,
                    time == null
                            ? PURPLE
                            : Color.WHITE,
                    true
            );

            indicator.setGravity(Gravity.CENTER);

            indicator.setBackground(
                    background(
                            time == null
                                    ? Color.rgb(240, 235, 250)
                                    : PURPLE,
                            50
                    )
            );

            card.addView(
                    indicator,
                    new LinearLayout.LayoutParams(
                            dp(35),
                            dp(35)
                    )
            );

            card.setOnClickListener(
                    v -> chooseAppTime(entry)
            );
        }

        if (visible == 0) {

            TextView empty = text(
                    selectedOnly
                            ? "No selected apps match your search."
                            : "No matching installed apps found.",
                    14,
                    GRAY,
                    false
            );

            empty.setGravity(Gravity.CENTER);

            empty.setPadding(
                    dp(12),
                    dp(28),
                    dp(12),
                    dp(28)
            );

            appContainer.addView(empty);
        }
    }

    // App selection is no longer blocked after saving.

    private void chooseAppTime(AppEntry entry) {

        boolean alreadySelected =
                selectedApps.containsKey(
                        entry.packageName
                );

        String[] options = alreadySelected
                ? new String[]{
                "Morning: 7 AM - 9 AM",
                "Evening: 6 PM - 9 PM",
                "Night: 9 PM - 11 PM",
                "Choose custom time",
                "Remove restriction"
        }
                : new String[]{
                "Morning: 7 AM - 9 AM",
                "Evening: 6 PM - 9 PM",
                "Night: 9 PM - 11 PM",
                "Choose custom time"
        };

        new AlertDialog.Builder(this)
                .setTitle(entry.name)
                .setItems(
                        options,
                        (dialog, which) -> {

                            if (which == 0) {

                                setTime(
                                        entry,
                                        420,
                                        540
                                );

                            } else if (which == 1) {

                                setTime(
                                        entry,
                                        1080,
                                        1260
                                );

                            } else if (which == 2) {

                                setTime(
                                        entry,
                                        1260,
                                        1380
                                );

                            } else if (which == 3) {

                                chooseCustomTime(entry);

                            } else if (alreadySelected &&
                                    which == 4) {

                                removeApp(entry);
                            }
                        }
                )
                .setNegativeButton(
                        "Cancel",
                        null
                )
                .show();
    }

    private void removeApp(AppEntry entry) {

        selectedApps.remove(
                entry.packageName
        );

        // Save immediately so removed apps no longer
        // remain in the Accessibility Service plan.

        persistApps();

        refreshScreen();

        Toast.makeText(
                this,
                entry.name + " restriction removed",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void chooseCustomTime(AppEntry entry) {

        LockTime existing =
                selectedApps.get(
                        entry.packageName
                );

        Calendar now =
                Calendar.getInstance();

        int defaultStart = existing != null
                ? existing.start
                : now.get(Calendar.HOUR_OF_DAY) * 60
                  + now.get(Calendar.MINUTE);

        TimePickerDialog startPicker =
                new TimePickerDialog(
                        this,
                        (view, startHour, startMinute) -> {

                            int start =
                                    startHour * 60 + startMinute;

                            int defaultEnd = existing != null
                                    ? existing.end
                                    : (start + 60) % 1440;

                            TimePickerDialog endPicker =
                                    new TimePickerDialog(
                                            this,
                                            (v, endHour, endMinute) -> {

                                                int end =
                                                        endHour * 60
                                                                + endMinute;

                                                if (start == end) {

                                                    Toast.makeText(
                                                            this,
                                                            "Start and end time cannot be the same",
                                                            Toast.LENGTH_LONG
                                                    ).show();

                                                    return;
                                                }

                                                setTime(
                                                        entry,
                                                        start,
                                                        end
                                                );
                                            },
                                            defaultEnd / 60,
                                            defaultEnd % 60,
                                            false
                                    );

                            endPicker.setTitle(
                                    "Restriction end time"
                            );

                            endPicker.show();
                        },
                        defaultStart / 60,
                        defaultStart % 60,
                        false
                );

        startPicker.setTitle(
                "Restriction start time"
        );

        startPicker.show();
    }

    // Updates selection immediately and saves it.

    private void setTime(
            AppEntry entry,
            int start,
            int end
    ) {

        selectedApps.put(
                entry.packageName,
                new LockTime(start, end)
        );

        boolean saved = persistApps();

        refreshScreen();

        if (saved) {

            Toast.makeText(
                    this,
                    entry.name + " restriction updated",
                    Toast.LENGTH_SHORT
            ).show();

        } else {

            Toast.makeText(
                    this,
                    "Selection updated but could not save",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // Save the actual selected apps and times to preferences.
    // This is also used by the Accessibility Service.

    private boolean persistApps() {

        JSONArray array = new JSONArray();

        try {

            for (Map.Entry<String, LockTime> entry :
                    selectedApps.entrySet()) {

                JSONObject object =
                        new JSONObject();

                object.put(
                        "pkg",
                        entry.getKey()
                );

                object.put(
                        "start",
                        entry.getValue().start
                );

                object.put(
                        "end",
                        entry.getValue().end
                );

                array.put(object);
            }

            boolean saved = preferences.edit()
                    .putString(
                            "apps",
                            array.toString()
                    )
                    .commit();

            if (saved) {
                planSaved = !selectedApps.isEmpty();
            }

            return saved;

        } catch (Exception e) {

            return false;
        }
    }

    private void confirmSave() {

        if (selectedApps.isEmpty()) {

            Toast.makeText(
                    this,
                    "Select at least one app",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Save Daily Focus Plan?")
                .setMessage(
                        "You selected " +
                                selectedApps.size() +
                                " apps.\n\n" +
                                "Your restrictions will be saved " +
                                "and can be edited anytime. " +
                                "You can add more apps, change times, " +
                                "or remove apps whenever you want."
                )
                .setPositiveButton(
                        "Save Plan",
                        (dialog, which) -> savePlan()
                )
                .setNegativeButton(
                        "Cancel",
                        null
                )
                .show();
    }

    private void savePlan() {

        // Save the complete list. This does not lock
        // the user out from making further changes.

        boolean saved = persistApps();

        if (!saved) {

            Toast.makeText(
                    this,
                    "Could not save focus plan",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        preferences.edit()
                .putString(
                        "saved_date",
                        today()
                )
                .apply();

        planSaved = true;

        refreshScreen();

        new AlertDialog.Builder(this)
                .setTitle("Focus plan saved!")
                .setMessage(
                        "Your " +
                                selectedApps.size() +
                                " selected app restrictions are saved.\n\n" +
                                "You can add more apps, change restriction " +
                                "times, or remove apps at any time.\n\n" +
                                "Make sure the StudyLock Accessibility Service " +
                                "is enabled for app restrictions to operate."
                )
                .setPositiveButton("OK", null)
                .show();
    }
}