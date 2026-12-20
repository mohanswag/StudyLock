
package com.example.simplenotes;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

public class TutorStore {

    private final SharedPreferences prefs;

    public TutorStore(Context context) {
        prefs = context.getSharedPreferences(
                "studylock_tutor",
                Context.MODE_PRIVATE
        );
    }

    public JSONArray readArray(String key) {
        try {
            return new JSONArray(
                    prefs.getString(key, "[]")
            );
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    private boolean saveArray(String key, JSONArray array) {
        return prefs.edit()
                .putString(key, array.toString())
                .commit();
    }

    private boolean append(
            String key,
            JSONObject entry,
            int maximum
    ) {
        JSONArray old = readArray(key);
        JSONArray updated = new JSONArray();

        // Keep the newest records.
        int first = Math.max(0, old.length() - maximum + 1);

        for (int i = first; i < old.length(); i++) {
            updated.put(old.opt(i));
        }

        updated.put(entry);
        return saveArray(key, updated);
    }

    public boolean saveMessage(
            String subject,
            String sender,
            String message,
            String mode
    ) {
        try {
            JSONObject entry = new JSONObject();
            entry.put("subject", subject);
            entry.put("sender", sender);
            entry.put("message", message);
            entry.put("mode", mode);
            entry.put("time", System.currentTimeMillis());

            return append("history", entry, 150);
        } catch (Exception e) {
            return false;
        }
    }

    public JSONArray history() {
        return readArray("history");
    }

    public boolean bookmark(
            String subject,
            String answer
    ) {
        try {
            JSONObject entry = new JSONObject();
            entry.put("subject", subject);
            entry.put("answer", answer);
            entry.put("time", System.currentTimeMillis());

            return append("bookmarks", entry, 100);
        } catch (Exception e) {
            return false;
        }
    }

    public JSONArray bookmarks() {
        return readArray("bookmarks");
    }

    public boolean saveMockResult(
            String subject,
            String question,
            int score
    ) {
        try {
            JSONObject entry = new JSONObject();
            entry.put("subject", subject);
            entry.put("question", question);
            entry.put("score", score);
            entry.put("time", System.currentTimeMillis());

            return append("mock_results", entry, 200);
        } catch (Exception e) {
            return false;
        }
    }

    public JSONArray mockResults() {
        return readArray("mock_results");
    }

    public boolean clearHistory() {
        return prefs.edit()
                .remove("history")
                .commit();
    }
}
