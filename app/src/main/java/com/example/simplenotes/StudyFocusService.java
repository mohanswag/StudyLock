package com.example.simplenotes;

import android.accessibilityservice.AccessibilityService;
import android.content.SharedPreferences;
import android.view.accessibility.AccessibilityEvent;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Calendar;

public class StudyFocusService extends AccessibilityService {

    private static final String LOCK_PREFS = "daily_app_lock";
    private static final String STUDY_PREFS = "study_data";

    private boolean redirecting = false;

    private boolean isProtected(String pkg) {

        if (pkg == null) return true;

        return pkg.equals(getPackageName())
                || pkg.equals("com.android.settings")
                || pkg.equals("com.android.systemui")
                || pkg.equals("com.android.phone")
                || pkg.equals("com.android.dialer")
                || pkg.equals("com.google.android.dialer")
                || pkg.equals("com.google.android.apps.dialer")
                || pkg.equals("com.android.contacts")
                || pkg.equals("com.google.android.contacts")
                || pkg.contains("permissioncontroller")
                || pkg.contains("emergency")
                || pkg.contains("launcher");
    }

    private boolean withinTime(int now, int start, int end) {

        if (start < 0 || start >= 1440
                || end < 0 || end >= 1440
                || start == end) {
            return false;
        }

        // Same-day restriction
        if (start < end) {
            return now >= start && now < end;
        }

        // Overnight restriction
        return now >= start || now < end;
    }

    private boolean isPaused() {

        SharedPreferences prefs = getSharedPreferences(
                STUDY_PREFS,
                MODE_PRIVATE
        );

        return prefs.getBoolean("focus_paused", false);
    }

    private boolean isRestricted(String packageName) {

        SharedPreferences prefs = getSharedPreferences(
                LOCK_PREFS,
                MODE_PRIVATE
        );

        String savedApps = prefs.getString("apps", "[]");

        Calendar calendar = Calendar.getInstance();

        int now = calendar.get(Calendar.HOUR_OF_DAY) * 60
                + calendar.get(Calendar.MINUTE);

        try {

            JSONArray apps = new JSONArray(savedApps);

            for (int i = 0; i < apps.length(); i++) {

                JSONObject app = apps.getJSONObject(i);

                String savedPackage = app.getString("pkg");

                if (!packageName.equals(savedPackage)) {
                    continue;
                }

                int start = app.getInt("start");
                int end = app.getInt("end");

                return withinTime(now, start, end);
            }

        } catch (Exception e) {
            // Invalid plan: do not block apps.
        }

        return false;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

        if (event == null) return;

        int eventType = event.getEventType();

        if (eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                && eventType != AccessibilityEvent.TYPE_WINDOWS_CHANGED) {
            return;
        }

        CharSequence packageName = event.getPackageName();

        if (packageName == null) return;

        String currentPackage = packageName.toString();

        if (isProtected(currentPackage)) {
            redirecting = false;
            return;
        }

        // Allow access if the user has paused restrictions.
        if (isPaused()) {
            redirecting = false;
            return;
        }

        // If this app is not restricted right now, allow it.
        if (!isRestricted(currentPackage)) {
            redirecting = false;
            return;
        }

        // Prevent repeated global actions from rapid events.
        if (redirecting) return;

        redirecting = true;

        performGlobalAction(GLOBAL_ACTION_HOME);
    }

    @Override
    public void onInterrupt() {
        redirecting = false;
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        redirecting = false;
    }
}