
package com.example.simplenotes;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.AlarmManager;
import android.app.AppOpsManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Process;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.view.ViewCompat;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private EditText subjectInput, noteInput;
    private Button startTimeButton, endTimeButton, saveButton;
    private Button dailyAppLockButton, pauseFocusButton, openAITutorButton, saveNoteButton;
    private TextView scheduleText, savedNoteText, focusStateText, planSummaryText;
    private ScrollView dashboardScroll;
    private View heroOrb;
    private SharedPreferences preferences;
    private ObjectAnimator floatingAnimator;
    private int startMinutes = -1, endMinutes = -1;
    private int pageColor, cardColor, inputColor, mainText, subText, accentText;
    private boolean darkMode;
    private LinearLayout usageList;
    private TextView usageTotal, usageSubtitle;
    private boolean showAllApps = false, destroyed = false;
    private int usageRequestId = 0;

    private final ExecutorService usageExecutor =
            Executors.newSingleThreadExecutor();

    private List<AppUsageRecord> usageRecords = new ArrayList<>();

    private static class AppUsageRecord {
        final String packageName;
        String displayName;
        long time;
        int opens;

        AppUsageRecord(String pkg) {
            packageName = pkg;
            displayName = pkg;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences ui = getSharedPreferences(
                "study_ui", MODE_PRIVATE
        );

        AppCompatDelegate.setDefaultNightMode(ui.getInt(
                "theme_mode",
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        ));

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        preferences = getSharedPreferences(
                "study_data", MODE_PRIVATE
        );

        bindViews();
        detectTheme();
        applyPremiumTheme();
        stylePremiumNotebookCard();

        // Make all four feature cards the same size
        normalizeFeatureCardSizes();

        connectActions();
        configureModernDashboard();
        createUsageIntelligence();

        loadSchedule();
        loadNote();
        updatePauseButton();
        updateFocusStatus();
        updatePlannedStudyMetric();
        requestNotificationPermission();
        animateEntrance();
    }

    private void bindViews() {
        subjectInput = findViewById(R.id.subjectInput);
        noteInput = findViewById(R.id.noteInput);
        startTimeButton = findViewById(R.id.startTimeButton);
        endTimeButton = findViewById(R.id.endTimeButton);
        saveButton = findViewById(R.id.saveButton);
        dailyAppLockButton = findViewById(R.id.dailyAppLockButton);
        pauseFocusButton = findViewById(R.id.pauseFocusButton);
        openAITutorButton = findViewById(R.id.openAITutorButton);
        saveNoteButton = findViewById(R.id.saveNoteButton);
        scheduleText = findViewById(R.id.scheduleText);
        savedNoteText = findViewById(R.id.savedNoteText);
        focusStateText = findViewById(R.id.focusStateText);
        planSummaryText = findViewById(R.id.planSummaryText);
        dashboardScroll = findViewById(R.id.dashboardScroll);
        heroOrb = findViewById(R.id.heroOrb);
    }

    private int dp(float value) {
        return Math.round(
                value * getResources().getDisplayMetrics().density
        );
    }

    private GradientDrawable shape(int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));

        if (stroke != Color.TRANSPARENT) {
            d.setStroke(dp(1), stroke);
        }

        return d;
    }

    private GradientDrawable gradient(
            int first, int middle, int last, int radius
    ) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{first, middle, last}
        );

        d.setCornerRadius(dp(radius));
        return d;
    }

    private void detectTheme() {
        darkMode = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;

        pageColor = darkMode ? 0xFF0C1020 : 0xFFF7F7FC;
        cardColor = darkMode ? 0xFF1D243A : Color.WHITE;
        inputColor = darkMode ? 0xFF30354E : 0xFFEFF0F8;
        mainText = darkMode ? Color.WHITE : 0xFF201E34;
        subText = darkMode ? 0xFFC8C9D8 : 0xFF646579;
        accentText = darkMode ? 0xFFBFAAFF : 0xFF6948BE;
    }

    private void colorText(int id, int color) {
        TextView t = findViewById(id);
        if (t != null) t.setTextColor(color);
    }

    private void surface(int id, int color, int radius) {
        View view = findViewById(id);

        if (view != null) {
            view.setBackground(shape(
                    color,
                    radius,
                    darkMode ? 0xFF373B58 : 0xFFE8E7F4
            ));
            view.setElevation(dp(3));
        }
    }

    private void styleButton(Button b) {
        if (b == null) return;

        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        ViewCompat.setBackgroundTintList(b, null);
        b.setBackground(gradient(
                0xFF8F6DFF,
                0xFF7957EE,
                0xFF5A44D0,
                17
        ));

        b.setStateListAnimator(null);
        addPressAnimation(b);
    }

    private void styleSoftButton(Button b) {
        if (b == null) return;

        b.setAllCaps(false);
        b.setTextColor(mainText);
        ViewCompat.setBackgroundTintList(b, null);
        b.setBackground(shape(
                inputColor, 15, Color.TRANSPARENT
        ));

        b.setStateListAnimator(null);
        addPressAnimation(b);
    }

    private void applyPremiumTheme() {
        findViewById(R.id.studyRoot)
                .setBackgroundColor(pageColor);

        getWindow().setStatusBarColor(pageColor);
        getWindow().setNavigationBarColor(pageColor);

        int flags = getWindow()
                .getDecorView()
                .getSystemUiVisibility();

        if (darkMode) {
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        } else {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }

        getWindow().getDecorView()
                .setSystemUiVisibility(flags);

        findViewById(R.id.logoBadge)
                .setBackgroundResource(
                        R.drawable.bg_studylock_logo_frame
                );

        colorText(R.id.appTitle, mainText);
        colorText(R.id.eyebrowText, accentText);

        View hero = findViewById(R.id.heroCard);

        hero.setBackground(gradient(
                0xFF2E2259,
                0xFF3D2C71,
                0xFF1E285A,
                29
        ));

        hero.setElevation(dp(8));

        heroOrb.setBackground(gradient(
                0xFF8467E3,
                0xFF5642A3,
                0xFF3D2F83,
                100
        ));

        findViewById(R.id.heroStatusPanel)
                .setBackground(shape(
                        0xFF453976,
                        18,
                        Color.TRANSPARENT
                ));

        styleButton(findViewById(R.id.heroActionButton));

        surface(R.id.aiFeatureCard,
                darkMode ? 0xFF2A244A : 0xFFEAE2FF, 24);

        surface(R.id.focusFeatureCard,
                darkMode ? 0xFF193C3C : 0xFFDDF7EF, 24);

        surface(R.id.plannerFeatureCard,
                darkMode ? 0xFF23364B : 0xFFE1F0FF, 24);

        surface(R.id.notesFeatureCard,
                darkMode ? 0xFF453229 : 0xFFFFEDDB, 24);

        colorText(R.id.aiCardTitle,
                darkMode ? Color.WHITE : 0xFF412C78);

        colorText(R.id.focusCardTitle,
                darkMode ? Color.WHITE : 0xFF1D634F);

        colorText(R.id.plannerCardTitle,
                darkMode ? Color.WHITE : 0xFF2A538F);

        colorText(R.id.notesCardTitle,
                darkMode ? Color.WHITE : 0xFF855028);

        colorText(R.id.aiCardDesc,
                darkMode ? 0xFFC9B9E9 : 0xFF6A539C);

        colorText(R.id.focusCardDesc,
                darkMode ? 0xFFA7DACC : 0xFF47816E);

        colorText(R.id.plannerCardDesc,
                darkMode ? 0xFFBBD0EB : 0xFF4972A0);

        colorText(R.id.notesCardDesc,
                darkMode ? 0xFFE5C6AD : 0xFF9D6C49);

        surface(R.id.plannerPanel, cardColor, 24);
        surface(R.id.focusPanel, cardColor, 24);
        surface(R.id.aiPanel,
                darkMode ? 0xFF24203F : 0xFFEDE8FF, 24);
        surface(R.id.notesPanel, cardColor, 24);

        int[] headings = {
                R.id.toolsHeading,
                R.id.plannerHeading,
                R.id.focusHeading,
                R.id.aiHeading,
                R.id.notesHeading
        };

        for (int id : headings) {
            colorText(id, mainText);
        }

        colorText(R.id.toolsCaption, accentText);
        colorText(R.id.plannerLabel, accentText);
        colorText(R.id.scheduleText, subText);
        colorText(R.id.focusDescription, subText);
        colorText(R.id.aiDescription, subText);
        colorText(R.id.savedNoteText, subText);
        colorText(R.id.footerText, subText);

        for (EditText field :
                new EditText[]{subjectInput, noteInput}) {

            field.setTextColor(mainText);
            field.setHintTextColor(subText);
            field.setBackground(shape(
                    inputColor, 15, Color.TRANSPARENT
            ));
        }

        styleSoftButton(startTimeButton);
        styleSoftButton(endTimeButton);

        for (Button b : new Button[]{
                saveButton,
                dailyAppLockButton,
                pauseFocusButton,
                openAITutorButton,
                saveNoteButton
        }) {
            styleButton(b);
        }

        View dock = findViewById(R.id.bottomDock);
        dock.setBackground(shape(
                darkMode ? 0xFF1B2136 : Color.WHITE,
                23,
                Color.TRANSPARENT
        ));

        dock.setElevation(dp(12));

        colorText(R.id.navHome, accentText);
        colorText(R.id.navAi,
                darkMode ? 0xFFA1A3B9 : 0xFF6C6B84);
        colorText(R.id.navNotes,
                darkMode ? 0xFFA1A3B9 : 0xFF6C6B84);
    }

    // ========================================
    // PREMIUM NOTEBOOKS CARD
    // ========================================

    private void stylePremiumNotebookCard() {

        LinearLayout card = findViewById(R.id.notesFeatureCard);
        TextView title = findViewById(R.id.notesCardTitle);
        TextView desc = findViewById(R.id.notesCardDesc);

        if (card == null || title == null || desc == null) return;

        // Keep the existing lavender notebook card design.
        GradientDrawable bg = gradient(
                darkMode ? 0xFF55408D : 0xFFF4EDFF,
                darkMode ? 0xFF382C60 : 0xFFEEE6FF,
                darkMode ? 0xFF25243F : 0xFFE5DEFA,
                24
        );

        bg.setStroke(
                dp(1),
                darkMode ? 0xFF7963B4 : 0xFFD6C5F8
        );

        card.setBackground(bg);
        card.setElevation(dp(5));
        card.setPadding(dp(16), dp(15), dp(16), dp(14));
        card.setClickable(true);
        card.setFocusable(true);
        card.setContentDescription("Open Notebooks");

        // Remove the old icon/badge views while preserving title and description.
        for (int i = card.getChildCount() - 1; i >= 0; i--) {
            View child = card.getChildAt(i);

            if (child != title && child != desc) {
                card.removeViewAt(i);
            }
        }

        // Add the notebook image without a purple badge background.
        FrameLayout iconContainer = new FrameLayout(this);
        iconContainer.setBackgroundColor(Color.TRANSPARENT);

        card.addView(
                iconContainer,
                0,
                new LinearLayout.LayoutParams(
                        dp(54),
                        dp(54)
                )
        );

        ImageView notebookIcon = new ImageView(this);
        notebookIcon.setImageResource(R.drawable.notebook_icon);
        notebookIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        notebookIcon.setBackgroundColor(Color.TRANSPARENT);
        notebookIcon.setPadding(0, 0, 0, 0);

        iconContainer.addView(
                notebookIcon,
                new FrameLayout.LayoutParams(-1, -1)
        );

        title.setText("Notebooks");
        title.setTextColor(
                darkMode ? Color.WHITE : 0xFF332254
        );
        title.setTextSize(16);
        title.setTypeface(null, Typeface.BOLD);

        desc.setVisibility(View.GONE);

        ViewGroup.LayoutParams params = card.getLayoutParams();

        if (params != null) {
            params.height = dp(184);
            card.setLayoutParams(params);
        }
    }

    // ========================================
    // UNIFORM FEATURE CARD SIZES
    // ========================================

    private void normalizeFeatureCardSizes() {

        int[] cardIds = {
                R.id.notesFeatureCard,
                R.id.aiFeatureCard,
                R.id.focusFeatureCard,
                R.id.plannerFeatureCard
        };

        int cardHeight = dp(184);

        for (int id : cardIds) {

            View card = findViewById(id);

            if (card == null) continue;

            ViewGroup.LayoutParams params =
                    card.getLayoutParams();

            if (params != null) {
                params.height = cardHeight;
                card.setLayoutParams(params);
            }

            card.setMinimumHeight(cardHeight);

            card.setPadding(
                    dp(16),
                    dp(15),
                    dp(16),
                    dp(14)
            );
        }
    }

    // ========================================
    // BUTTON ANIMATIONS
    // ========================================

    private void addPressAnimation(View view) {
        if (view == null) return;

        view.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {

                case android.view.MotionEvent.ACTION_DOWN:
                    v.animate()
                            .scaleX(0.96f)
                            .scaleY(0.96f)
                            .setDuration(110)
                            .start();
                    break;

                case android.view.MotionEvent.ACTION_UP:
                case android.view.MotionEvent.ACTION_CANCEL:
                    v.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(180)
                            .start();
                    break;
            }

            return false;
        });
    }

    // ========================================
    // BUTTON ACTIONS
    // ========================================

    private void connectActions() {

        startTimeButton.setOnClickListener(
                v -> showTimePicker(true)
        );

        endTimeButton.setOnClickListener(
                v -> showTimePicker(false)
        );

        saveButton.setOnClickListener(
                v -> saveSchedule()
        );

        saveNoteButton.setOnClickListener(
                v -> saveNote()
        );

        View.OnClickListener openFocus = v ->
                startActivity(new Intent(
                        this,
                        DailyAppLockActivity.class
                ));

        View.OnClickListener openTutor = v ->
                startActivity(new Intent(
                        this,
                        AITutorActivity.class
                ));

        dailyAppLockButton.setOnClickListener(openFocus);

        findViewById(R.id.focusFeatureCard)
                .setOnClickListener(openFocus);

        openAITutorButton.setOnClickListener(openTutor);

        findViewById(R.id.aiFeatureCard)
                .setOnClickListener(openTutor);

        findViewById(R.id.notesFeatureCard)
                .setOnClickListener(v ->
                        startActivity(new Intent(
                                MainActivity.this,
                                NotebooksActivity.class
                        ))
                );

        findViewById(R.id.plannerFeatureCard)
                .setOnClickListener(v ->
                        revealModernPanel(R.id.plannerSection)
                );

        pauseFocusButton.setOnClickListener(v -> {

            boolean paused = preferences.getBoolean(
                    "focus_paused", false
            );

            preferences.edit()
                    .putBoolean("focus_paused", !paused)
                    .apply();

            updatePauseButton();
            updateFocusStatus();

            celebrate(findViewById(R.id.focusPanel));
        });

        findViewById(R.id.navHome)
                .setOnClickListener(v -> {
                    hideModernPanels();
                    dashboardScroll.smoothScrollTo(0, 0);
                });

        findViewById(R.id.navAi)
                .setOnClickListener(openTutor);

        findViewById(R.id.navNotes)
                .setOnClickListener(v -> showProfileOptions());

        int[] pressables = {
                R.id.aiFeatureCard,
                R.id.focusFeatureCard,
                R.id.plannerFeatureCard,
                R.id.notesFeatureCard,
                R.id.navHome,
                R.id.navAi,
                R.id.navNotes
        };

        for (int id : pressables) {
            addPressAnimation(findViewById(id));
        }
    }

    // ========================================
    // UPDATED BOTTOM NAVIGATION
    // ========================================

    private void configureModernDashboard() {

        View heroActionButton = findViewById(R.id.heroActionButton);

        if (heroActionButton != null) {
            heroActionButton.setVisibility(View.GONE);
        }

        View focusTab = findViewById(R.id.navFocus);

        if (focusTab != null) {
            focusTab.setVisibility(View.GONE);
        }

        setNavigationItem(
                R.id.navHome,
                "Home",
                accentText
        );

        int inactiveColor = darkMode
                ? 0xFFA1A3B9
                : 0xFF6C6B84;

        setNavigationItem(
                R.id.navAi,
                "Learn",
                inactiveColor
        );

        setNavigationItem(
                R.id.navNotes,
                "Profile",
                inactiveColor
        );
    }

    private void setNavigationItem(
            int viewId,
            String label,
            int color
    ) {
        TextView tab = findViewById(viewId);

        if (tab == null) return;

        tab.setText(label);
        tab.setTextColor(color);
        tab.setCompoundDrawablePadding(dp(5));

        tab.setCompoundDrawableTintList(
                ColorStateList.valueOf(color)
        );
    }

    private void hideModernPanels() {

        int[] ids = {
                R.id.plannerSection,
                R.id.focusSection,
                R.id.aiSection,
                R.id.notesSection
        };

        for (int id : ids) {
            View v = findViewById(id);

            if (v != null) {
                v.setVisibility(View.GONE);
            }
        }
    }

    private void revealModernPanel(int selected) {

        int[] ids = {
                R.id.plannerSection,
                R.id.focusSection,
                R.id.aiSection,
                R.id.notesSection
        };

        for (int id : ids) {
            View view = findViewById(id);

            if (view != null) {
                view.setVisibility(
                        id == selected
                                ? View.VISIBLE
                                : View.GONE
                );
            }
        }

        View panel = findViewById(selected);

        if (panel != null) {
            dashboardScroll.post(() ->
                    dashboardScroll.smoothScrollTo(
                            0,
                            Math.max(0, panel.getTop() - dp(14))
                    )
            );
        }
    }

    // ========================================
    // PROFILE
    // ========================================

    private void showProfileOptions() {

        String[] options = {
                "Appearance",
                "Usage Access",
                "Accessibility Settings",
                "About StudyLock"
        };

        new AlertDialog.Builder(this)
                .setTitle("Profile & Settings")
                .setItems(options, (dialog, which) -> {

                    if (which == 0) {
                        showThemePicker();

                    } else if (which == 1) {
                        openSettings(
                                Settings.ACTION_USAGE_ACCESS_SETTINGS
                        );

                    } else if (which == 2) {
                        openSettings(
                                Settings.ACTION_ACCESSIBILITY_SETTINGS
                        );

                    } else {
                        new AlertDialog.Builder(this)
                                .setTitle("StudyLock")
                                .setMessage(
                                        "Plan learning sessions, track app usage, "
                                                + "and manage distractions. Notebook "
                                                + "encryption is not yet implemented."
                                )
                                .setPositiveButton("OK", null)
                                .show();
                    }
                })
                .show();
    }

    private void openSettings(String action) {
        try {
            startActivity(new Intent(action));

        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Open this setting in phone Settings",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // ========================================
    // THEME PICKER
    // ========================================

    private void showThemePicker() {

        String[] choices = {
                "System Default",
                "Light Mode",
                "Dark Mode"
        };

        int saved = getSharedPreferences(
                "study_ui", MODE_PRIVATE
        ).getInt(
                "theme_mode",
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        );

        int selected =
                saved == AppCompatDelegate.MODE_NIGHT_NO ? 1
                        : saved == AppCompatDelegate.MODE_NIGHT_YES ? 2
                          : 0;

        new AlertDialog.Builder(this)
                .setTitle("Appearance")
                .setSingleChoiceItems(
                        choices,
                        selected,
                        (dialog, choice) -> {

                            int mode =
                                    choice == 1
                                            ? AppCompatDelegate.MODE_NIGHT_NO
                                            : choice == 2
                                              ? AppCompatDelegate.MODE_NIGHT_YES
                                              : AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;

                            getSharedPreferences(
                                    "study_ui", MODE_PRIVATE
                            ).edit()
                                    .putInt("theme_mode", mode)
                                    .apply();

                            dialog.dismiss();

                            AppCompatDelegate.setDefaultNightMode(mode);
                        }
                )
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ========================================
    // DAILY OVERVIEW
    // ========================================

    private void updateOverviewUsage(long millis, int opens) {

        TextView time = findViewById(R.id.overviewScreenTime);
        TextView count = findViewById(R.id.overviewAppOpens);

        if (time != null) {
            time.setText(
                    millis < 0 ? "—" : readableDuration(millis)
            );
        }

        if (count != null) {
            count.setText(
                    opens < 0 ? "—" : String.valueOf(opens)
            );
        }
    }

    private void updatePlannedStudyMetric() {

        TextView metric =
                findViewById(R.id.overviewStudyTime);

        if (metric != null) {
            metric.setText(
                    startMinutes >= 0 && endMinutes > startMinutes
                            ? readableDuration(
                            (endMinutes - startMinutes) * 60000L
                    )
                            : "—"
            );
        }
    }

    // ========================================
    // STUDY PLANNER
    // ========================================

    private void showTimePicker(boolean start) {

        Calendar now = Calendar.getInstance();

        new TimePickerDialog(
                this,
                (picker, hour, minute) -> {

                    int value = hour * 60 + minute;

                    if (start) {
                        startMinutes = value;

                        startTimeButton.setText(
                                "Start  " + formatTime(value)
                        );

                    } else {
                        endMinutes = value;

                        endTimeButton.setText(
                                "End  " + formatTime(value)
                        );
                    }
                },
                now.get(Calendar.HOUR_OF_DAY),
                now.get(Calendar.MINUTE),
                false
        ).show();
    }

    private String formatTime(int minutes) {

        return minutes < 0
                ? "--:--"
                : String.format(
                Locale.US,
                "%02d:%02d",
                minutes / 60,
                minutes % 60
        );
    }

    private void saveSchedule() {

        String subject = subjectInput
                .getText().toString().trim();

        if (subject.isEmpty()) {
            subjectInput.setError("Enter a subject");
            return;
        }

        if (startMinutes < 0 || endMinutes < 0) {
            Toast.makeText(
                    this,
                    "Choose start and end times",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (endMinutes <= startMinutes) {
            Toast.makeText(
                    this,
                    "End time must be after start time",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        try {
            SecureStudyStore.save(
                    this,
                    subject,
                    startMinutes,
                    endMinutes
            );

            preferences.edit()
                    .remove("subject")
                    .remove("start")
                    .remove("end")
                    .apply();

            displaySchedule(subject);
            scheduleAlarm(subject);
            updatePlannedStudyMetric();

            celebrate(findViewById(R.id.plannerPanel));

            Toast.makeText(
                    this,
                    "Study schedule saved",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Unable to save schedule",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void loadSchedule() {

        try {
            SecureStudyStore.Schedule saved =
                    SecureStudyStore.load(this);

            if (saved == null) {
                scheduleText.setText(
                        "No study session scheduled yet."
                );
                return;
            }

            startMinutes = saved.start;
            endMinutes = saved.end;

            subjectInput.setText(saved.subject);

            startTimeButton.setText(
                    "Start  " + formatTime(startMinutes)
            );

            endTimeButton.setText(
                    "End  " + formatTime(endMinutes)
            );

            displaySchedule(saved.subject);

        } catch (Exception e) {
            scheduleText.setText(
                    "Unable to read saved schedule."
            );
        }
    }

    private void displaySchedule(String subject) {

        scheduleText.setText(
                "✦  " + subject + "\n"
                        + formatTime(startMinutes)
                        + "  —  "
                        + formatTime(endMinutes)
        );
    }

    // ========================================
    // ALARM
    // ========================================

    private void scheduleAlarm(String subject) {

        try {
            AlarmManager manager =
                    (AlarmManager) getSystemService(
                            ALARM_SERVICE
                    );

            if (manager == null) return;

            Calendar next = Calendar.getInstance();

            next.set(
                    Calendar.HOUR_OF_DAY,
                    startMinutes / 60
            );

            next.set(
                    Calendar.MINUTE,
                    startMinutes % 60
            );

            next.set(Calendar.SECOND, 0);
            next.set(Calendar.MILLISECOND, 0);

            if (next.getTimeInMillis()
                    <= System.currentTimeMillis()) {
                next.add(Calendar.DAY_OF_YEAR, 1);
            }

            Intent intent = new Intent(
                    this,
                    StudyAlarmReceiver.class
            );

            intent.putExtra("subject", subject);

            PendingIntent pending =
                    PendingIntent.getBroadcast(
                            this,
                            100,
                            intent,
                            PendingIntent.FLAG_UPDATE_CURRENT
                                    | PendingIntent.FLAG_IMMUTABLE
                    );

            long when = next.getTimeInMillis();

            if (Build.VERSION.SDK_INT >= 31
                    && !manager.canScheduleExactAlarms()) {

                manager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        when,
                        pending
                );

            } else {
                try {
                    manager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            when,
                            pending
                    );

                } catch (SecurityException e) {
                    manager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            when,
                            pending
                    );
                }
            }

        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Schedule saved, but alarm setup failed",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void requestNotificationPermission() {

        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{
                            Manifest.permission.POST_NOTIFICATIONS
                    },
                    101
            );
        }
    }

    // ========================================
    // EXISTING QUICK NOTE
    // ========================================

    private void saveNote() {

        String note = noteInput
                .getText().toString().trim();

        if (note.isEmpty()) {
            noteInput.setError("Write your note first");
            return;
        }

        preferences.edit()
                .putString("study_note", note)
                .apply();

        savedNoteText.setText(note);
        celebrate(findViewById(R.id.notesPanel));

        Toast.makeText(
                this,
                "Note saved",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void loadNote() {

        String note = preferences.getString(
                "study_note", ""
        );

        if (note == null || note.isEmpty()) {
            savedNoteText.setText("No saved note yet.");

        } else {
            noteInput.setText(note);
            savedNoteText.setText(note);
        }
    }

    // ========================================
    // FOCUS SHIELD
    // ========================================

    private void updatePauseButton() {

        boolean paused = preferences.getBoolean(
                "focus_paused", false
        );

        pauseFocusButton.setText(
                paused
                        ? "Resume Focus Restrictions"
                        : "Pause Focus Restrictions"
        );

        pauseFocusButton.setTextColor(Color.WHITE);
    }

    private void updateFocusStatus() {

        boolean paused = preferences.getBoolean(
                "focus_paused", false
        );

        int count = 0;

        try {
            SharedPreferences daily = getSharedPreferences(
                    "daily_app_lock",
                    MODE_PRIVATE
            );

            count = new JSONArray(
                    daily.getString("apps", "[]")
            ).length();

        } catch (Exception ignored) {
        }

        if (paused) {
            focusStateText.setText(
                    "Focus Shield · Paused"
            );

            planSummaryText.setText(
                    "Restrictions are temporarily paused."
            );

        } else {
            focusStateText.setText(
                    "Focus Shield · Ready"
            );

            planSummaryText.setText(
                    count > 0
                            ? count
                              + (count == 1 ? " app" : " apps")
                              + " configured in your daily focus plan."
                            : "Create a daily plan to limit distractions."
            );
        }
    }

    // ========================================
    // USAGE INTELLIGENCE
    // ========================================

    private TextView createText(
            String value,
            int size,
            int color,
            boolean bold
    ) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);

        if (bold) {
            t.setTypeface(null, Typeface.BOLD);
        }

        return t;
    }

    private void createUsageIntelligence() {

        LinearLayout home =
                findViewById(R.id.dashboardContent);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(
                dp(18), dp(20), dp(18), dp(20)
        );

        panel.setBackground(shape(
                darkMode ? 0xFF222B42 : Color.WHITE,
                24,
                darkMode ? 0xFF373B58 : 0xFFE8E7F4
        ));

        panel.setElevation(dp(3));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(-1, -2);

        cardParams.topMargin = dp(20);
        cardParams.bottomMargin = dp(12);

        panel.addView(createText(
                "Usage Intelligence",
                21,
                mainText,
                true
        ));

        usageSubtitle = createText(
                "Checking Usage Access...",
                12,
                subText,
                false
        );

        panel.addView(usageSubtitle);

        usageTotal = createText(
                "",
                25,
                mainText,
                true
        );

        LinearLayout.LayoutParams totalParams =
                new LinearLayout.LayoutParams(-1, -2);

        totalParams.topMargin = dp(15);
        panel.addView(usageTotal, totalParams);

        usageList = new LinearLayout(this);
        usageList.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams listParams =
                new LinearLayout.LayoutParams(-1, -2);

        listParams.topMargin = dp(12);
        panel.addView(usageList, listParams);

        home.addView(
                panel,
                Math.min(2, home.getChildCount()),
                cardParams
        );
    }

    private boolean hasUsageAccess() {

        AppOpsManager manager =
                (AppOpsManager) getSystemService(
                        Context.APP_OPS_SERVICE
                );

        return manager != null
                && manager.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                getPackageName()
        ) == AppOpsManager.MODE_ALLOWED;
    }

    private void refreshUsage() {

        if (destroyed || usageList == null) return;

        int request = ++usageRequestId;
        usageList.removeAllViews();

        if (!hasUsageAccess()) {

            updateOverviewUsage(-1, -1);

            usageTotal.setText("Permission required");

            usageSubtitle.setText(
                    "Allow StudyLock to view app usage history."
            );

            Button grant = new Button(this);
            grant.setText("Grant Usage Access");
            styleButton(grant);

            grant.setOnClickListener(v ->
                    openSettings(
                            Settings.ACTION_USAGE_ACCESS_SETTINGS
                    )
            );

            usageList.addView(grant);
            return;
        }

        usageTotal.setText("Loading...");
        usageSubtitle.setText(
                "Reading today's usage records"
        );

        usageExecutor.execute(() -> {

            List<AppUsageRecord> records =
                    queryUsageRecords();

            runOnUiThread(() -> {

                if (destroyed
                        || isFinishing()
                        || isDestroyed()
                        || request != usageRequestId) {
                    return;
                }

                usageRecords = records;
                renderUsageRecords();
            });
        });
    }

    private List<AppUsageRecord> queryUsageRecords() {

        List<AppUsageRecord> output =
                new ArrayList<>();

        try {
            UsageStatsManager manager =
                    (UsageStatsManager) getSystemService(
                            Context.USAGE_STATS_SERVICE
                    );

            if (manager == null) return output;

            Calendar today = Calendar.getInstance();

            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);

            long from = today.getTimeInMillis();
            long to = System.currentTimeMillis();

            Map<String, AppUsageRecord> apps =
                    new HashMap<>();

            Map<String, UsageStats> stats =
                    manager.queryAndAggregateUsageStats(
                            from, to
                    );

            if (stats != null) {
                for (UsageStats stat : stats.values()) {

                    if (stat == null
                            || stat.getPackageName() == null) {
                        continue;
                    }

                    long duration =
                            stat.getTotalTimeInForeground();

                    if (duration <= 0) continue;

                    AppUsageRecord record =
                            new AppUsageRecord(
                                    stat.getPackageName()
                            );

                    record.time = duration;

                    apps.put(
                            record.packageName,
                            record
                    );
                }
            }

            UsageEvents events =
                    manager.queryEvents(from, to);

            if (events != null) {
                UsageEvents.Event event =
                        new UsageEvents.Event();

                String previous = "";

                while (events.hasNextEvent()) {
                    events.getNextEvent(event);

                    String pkg = event.getPackageName();
                    if (pkg == null) continue;

                    if (event.getEventType()
                            == UsageEvents.Event.ACTIVITY_RESUMED) {

                        if (!pkg.equals(previous)) {
                            AppUsageRecord record =
                                    apps.get(pkg);

                            if (record != null) {
                                record.opens++;
                            }
                        }

                        previous = pkg;

                    } else if (
                            event.getEventType()
                                    == UsageEvents.Event.ACTIVITY_PAUSED
                                    && pkg.equals(previous)
                    ) {
                        previous = "";
                    }
                }
            }

            PackageManager pm = getPackageManager();

            for (AppUsageRecord record : apps.values()) {

                if (record.packageName.equals(
                        getPackageName()
                )) {
                    continue;
                }

                try {
                    ApplicationInfo info =
                            pm.getApplicationInfo(
                                    record.packageName,
                                    0
                            );

                    record.displayName =
                            pm.getApplicationLabel(info)
                                    .toString();

                } catch (Exception ignored) {
                }

                output.add(record);
            }

            Collections.sort(
                    output,
                    (a, b) -> Long.compare(
                            b.time,
                            a.time
                    )
            );

        } catch (Exception ignored) {
        }

        return output;
    }

    private String readableDuration(long ms) {

        long mins = ms / 60000;
        long hours = mins / 60;

        return hours > 0
                ? hours + "h " + (mins % 60) + "m"
                : mins > 0
                  ? mins + "m"
                  : "Under 1m";
    }

    private void renderUsageRecords() {

        usageList.removeAllViews();

        if (usageRecords.isEmpty()) {
            updateOverviewUsage(-1, -1);

            usageTotal.setText("No data");

            usageSubtitle.setText(
                    "No device usage records available today."
            );

            return;
        }

        long total = 0;
        int opens = 0;

        for (AppUsageRecord app : usageRecords) {
            total += app.time;
            opens += app.opens;
        }

        updateOverviewUsage(total, opens);

        usageTotal.setText(
                readableDuration(total)
                        + " reported app usage"
        );

        usageSubtitle.setText(
                "Top apps · Highest reported foreground use first"
        );

        int count = showAllApps
                ? usageRecords.size()
                : Math.min(3, usageRecords.size());

        long maximum = Math.max(
                1,
                usageRecords.get(0).time
        );

        for (int i = 0; i < count; i++) {

            AppUsageRecord app =
                    usageRecords.get(i);

            LinearLayout item =
                    new LinearLayout(this);

            item.setOrientation(
                    LinearLayout.VERTICAL
            );

            LinearLayout.LayoutParams itemParams =
                    new LinearLayout.LayoutParams(-1, -2);

            itemParams.topMargin = dp(16);

            item.addView(createText(
                    (i + 1) + ". " + app.displayName,
                    15,
                    mainText,
                    true
            ));

            item.addView(createText(
                    readableDuration(app.time)
                            + " · "
                            + app.opens
                            + " estimated opens",
                    12,
                    subText,
                    false
            ));

            ProgressBar bar = new ProgressBar(
                    this,
                    null,
                    android.R.attr.progressBarStyleHorizontal
            );

            bar.setMax(1000);

            bar.setProgress(
                    (int) Math.min(
                            1000,
                            app.time * 1000.0 / maximum
                    )
            );

            bar.setProgressTintList(
                    ColorStateList.valueOf(0xFFA88CFA)
            );

            bar.setProgressBackgroundTintList(
                    ColorStateList.valueOf(0xFF454B63)
            );

            LinearLayout.LayoutParams barParams =
                    new LinearLayout.LayoutParams(
                            -1,
                            dp(7)
                    );

            barParams.topMargin = dp(8);

            item.addView(bar, barParams);
            usageList.addView(item, itemParams);
        }

        if (usageRecords.size() > 3) {

            Button explore = new Button(this);

            explore.setText(
                    showAllApps
                            ? "Show Top 3"
                            : "Explore All Apps"
            );

            styleButton(explore);

            explore.setOnClickListener(v -> {
                showAllApps = !showAllApps;
                renderUsageRecords();
            });

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            -1,
                            dp(52)
                    );

            params.topMargin = dp(17);
            usageList.addView(explore, params);
        }
    }

    // ========================================
    // ANIMATIONS
    // ========================================

    private boolean animationsEnabled() {
        try {
            return Settings.Global.getFloat(
                    getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1f
            ) > 0f;

        } catch (Exception e) {
            return true;
        }
    }

    private void animateEntrance() {

        if (!animationsEnabled()) return;

        int[] sections = {
                R.id.headerRow,
                R.id.heroCard,
                R.id.sectionHeading,
                R.id.toolsGrid
        };

        for (int i = 0; i < sections.length; i++) {

            View v = findViewById(sections[i]);
            if (v == null) continue;

            v.setAlpha(0f);
            v.setTranslationY(dp(22));

            v.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(80L + i * 75L)
                    .setDuration(510)
                    .setInterpolator(
                            new DecelerateInterpolator()
                    )
                    .start();
        }

        View dock = findViewById(R.id.bottomDock);

        dock.setTranslationY(dp(76));
        dock.setAlpha(0f);

        dock.animate()
                .translationY(0f)
                .alpha(1f)
                .setStartDelay(280)
                .setDuration(530)
                .start();
    }

    private void celebrate(View v) {

        if (!animationsEnabled() || v == null) return;

        v.animate()
                .scaleX(1.018f)
                .scaleY(1.018f)
                .setDuration(130)
                .withEndAction(() ->
                        v.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(220)
                                .start()
                )
                .start();
    }

    private void startAmbientAnimation() {

        if (!animationsEnabled()
                || heroOrb == null
                || floatingAnimator != null) {
            return;
        }

        floatingAnimator = ObjectAnimator.ofFloat(
                heroOrb,
                "translationY",
                0f,
                -dp(11)
        );

        floatingAnimator.setDuration(1900);

        floatingAnimator.setRepeatCount(
                ValueAnimator.INFINITE
        );

        floatingAnimator.setRepeatMode(
                ValueAnimator.REVERSE
        );

        floatingAnimator.setInterpolator(
                new AccelerateDecelerateInterpolator()
        );

        floatingAnimator.start();
    }

    private void stopAmbientAnimation() {

        if (floatingAnimator != null) {
            floatingAnimator.cancel();
            floatingAnimator = null;
        }

        if (heroOrb != null) {
            heroOrb.setTranslationY(0f);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (preferences != null) {
            updatePauseButton();
            updateFocusStatus();
        }

        refreshUsage();
        startAmbientAnimation();
    }

    @Override
    protected void onPause() {
        stopAmbientAnimation();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        destroyed = true;
        usageRequestId++;
        usageExecutor.shutdownNow();
        stopAmbientAnimation();
        super.onDestroy();
    }
}
