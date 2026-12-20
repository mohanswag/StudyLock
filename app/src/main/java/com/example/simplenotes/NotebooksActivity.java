
package com.example.simplenotes;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NotebooksActivity extends AppCompatActivity {

    private final ExecutorService databaseExecutor =
            Executors.newSingleThreadExecutor();

    private final List<Note> notes = new ArrayList<>();

    private NotesDatabase database;
    private LinearLayout notesContainer;
    private TextView noteCount;
    private EditText searchInput;

    private boolean darkMode;
    private int pageColor, cardColor, textColor;
    private int mutedColor, inputColor;

    private static class Note {
        long id;
        String title;
        String content;
        long updatedAt;
    }

    private static class NotesDatabase
            extends SQLiteOpenHelper {

        NotesDatabase(Context context) {
            super(
                    context,
                    "studylock_notebooks.db",
                    null,
                    1
            );
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL(
                    "CREATE TABLE notes (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "title TEXT NOT NULL," +
                            "content TEXT NOT NULL," +
                            "updated_at INTEGER NOT NULL)"
            );
        }

        @Override
        public void onUpgrade(
                SQLiteDatabase db,
                int oldVersion,
                int newVersion
        ) {
            // Future database migrations go here.
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        darkMode =
                (getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK)
                        == Configuration.UI_MODE_NIGHT_YES;

        pageColor = darkMode ? 0xFF0E1426 : 0xFFF7F6FC;
        cardColor = darkMode ? 0xFF202940 : Color.WHITE;
        textColor = darkMode ? Color.WHITE : 0xFF241D3C;
        mutedColor = darkMode ? 0xFFBDC5D8 : 0xFF736C85;
        inputColor = darkMode ? 0xFF2B344E : 0xFFF0EDF9;

        getWindow().setStatusBarColor(pageColor);
        getWindow().setNavigationBarColor(pageColor);

        database = new NotesDatabase(this);

        buildScreen();

        databaseExecutor.execute(() -> {
            importExistingQuickNote();
            loadNotesFromDatabase();
        });
    }

    private int dp(float value) {
        return Math.round(
                value * getResources()
                        .getDisplayMetrics().density
        );
    }

    private GradientDrawable background(
            int color,
            float radius,
            int border
    ) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        if (border != Color.TRANSPARENT) {
            drawable.setStroke(dp(1), border);
        }

        return drawable;
    }

    private GradientDrawable purpleGradient() {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{
                        0xFF8161EF,
                        0xFF6746CD,
                        0xFF403374
                }
        );

        drawable.setCornerRadius(dp(24));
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

    private void buildScreen() {

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(pageColor);
        scrollView.setVerticalScrollBarEnabled(false);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(
                dp(20), dp(24), dp(20), dp(40)
        );

        scrollView.addView(page);
        setContentView(scrollView);

        // Header

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView back = text("‹", 35, textColor, false);
        back.setGravity(Gravity.CENTER);
        back.setBackground(background(
                cardColor, 14, Color.TRANSPARENT
        ));
        back.setContentDescription("Back to Home");
        back.setClickable(true);
        back.setFocusable(true);
        back.setOnClickListener(v -> finish());

        header.addView(back,
                new LinearLayout.LayoutParams(
                        dp(46), dp(46)
                ));

        LinearLayout heading = new LinearLayout(this);
        heading.setOrientation(LinearLayout.VERTICAL);
        heading.setPadding(dp(14), 0, 0, 0);

        heading.addView(
                text("Notebooks", 24, textColor, true)
        );

        heading.addView(
                text("YOUR PERSONAL KNOWLEDGE SPACE",
                        9, mutedColor, false)
        );

        header.addView(heading);
        page.addView(header);

        // Premium hero

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(
                dp(20), dp(22), dp(20), dp(22)
        );
        hero.setBackground(purpleGradient());

        LinearLayout.LayoutParams heroParams =
                new LinearLayout.LayoutParams(-1, -2);
        heroParams.topMargin = dp(24);

        page.addView(hero, heroParams);

        hero.addView(
                text("YOUR LEARNING LIBRARY",
                        11, 0xFFE4D9FF, true)
        );

        TextView heroTitle = text(
                "Every idea deserves a place.",
                23,
                Color.WHITE,
                true
        );

        LinearLayout.LayoutParams titleParams =
                new LinearLayout.LayoutParams(-1, -2);
        titleParams.topMargin = dp(12);
        hero.addView(heroTitle, titleParams);

        TextView heroDescription = text(
                "Save lessons, discoveries and important thoughts in one organized space.",
                13,
                0xFFE9E2FF,
                false
        );

        LinearLayout.LayoutParams descParams =
                new LinearLayout.LayoutParams(-1, -2);
        descParams.topMargin = dp(8);
        hero.addView(heroDescription, descParams);

        TextView create = text(
                "＋  Create new note     ↗",
                14,
                0xFF49328F,
                true
        );

        create.setGravity(Gravity.CENTER);
        create.setBackground(
                background(Color.WHITE, 15, Color.TRANSPARENT)
        );
        create.setClickable(true);
        create.setFocusable(true);
        create.setOnClickListener(v -> openEditor(null));

        LinearLayout.LayoutParams createParams =
                new LinearLayout.LayoutParams(-1, dp(50));
        createParams.topMargin = dp(20);
        hero.addView(create, createParams);

        // Search

        searchInput = new EditText(this);
        searchInput.setSingleLine(true);
        searchInput.setTextSize(14);
        searchInput.setTextColor(textColor);
        searchInput.setHintTextColor(mutedColor);
        searchInput.setHint("Search your notes...");
        searchInput.setPadding(
                dp(16), 0, dp(16), 0
        );
        searchInput.setBackground(
                background(inputColor, 17, Color.TRANSPARENT)
        );

        LinearLayout.LayoutParams searchParams =
                new LinearLayout.LayoutParams(-1, dp(54));
        searchParams.topMargin = dp(24);
        page.addView(searchInput, searchParams);

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start,
                    int count, int after
            ) {}

            @Override
            public void onTextChanged(
                    CharSequence s, int start,
                    int before, int count
            ) {
                renderNotes();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Section heading

        LinearLayout listHeading = new LinearLayout(this);
        listHeading.setOrientation(LinearLayout.HORIZONTAL);
        listHeading.setGravity(Gravity.CENTER_VERTICAL);

        TextView headingTitle =
                text("Your notes", 19, textColor, true);

        listHeading.addView(
                headingTitle,
                new LinearLayout.LayoutParams(0, -2, 1)
        );

        noteCount = text(
                "Loading...",
                12,
                mutedColor,
                false
        );

        listHeading.addView(noteCount);

        LinearLayout.LayoutParams headingParams =
                new LinearLayout.LayoutParams(-1, -2);
        headingParams.topMargin = dp(25);

        page.addView(listHeading, headingParams);

        notesContainer = new LinearLayout(this);
        notesContainer.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams notesParams =
                new LinearLayout.LayoutParams(-1, -2);
        notesParams.topMargin = dp(14);

        page.addView(notesContainer, notesParams);
    }

    // Import old Quick Note only once, without deleting it.

    private void importExistingQuickNote() {
        SharedPreferences migration =
                getSharedPreferences(
                        "notebooks_migration",
                        MODE_PRIVATE
                );

        if (migration.getBoolean(
                "legacy_imported", false
        )) {
            return;
        }

        String oldNote = getSharedPreferences(
                "study_data",
                MODE_PRIVATE
        ).getString("study_note", "");

        if (oldNote != null && !oldNote.trim().isEmpty()) {
            ContentValues values = new ContentValues();
            values.put("title", "My original study note");
            values.put("content", oldNote);
            values.put("updated_at", System.currentTimeMillis());

            long id = database.getWritableDatabase()
                    .insert("notes", null, values);

            if (id == -1) return;
        }

        migration.edit()
                .putBoolean("legacy_imported", true)
                .apply();
    }

    private void loadNotesFromDatabase() {
        List<Note> result = new ArrayList<>();

        try (Cursor cursor =
                     database.getReadableDatabase().query(
                             "notes",
                             new String[]{
                                     "id",
                                     "title",
                                     "content",
                                     "updated_at"
                             },
                             null, null, null, null,
                             "updated_at DESC, id DESC"
                     )) {

            while (cursor.moveToNext()) {
                Note note = new Note();

                note.id = cursor.getLong(0);
                note.title = cursor.getString(1);
                note.content = cursor.getString(2);
                note.updatedAt = cursor.getLong(3);

                result.add(note);
            }

        } catch (Exception e) {
            runOnUiThread(() ->
                    Toast.makeText(
                            this,
                            "Unable to load notebooks",
                            Toast.LENGTH_LONG
                    ).show()
            );
        }

        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;

            notes.clear();
            notes.addAll(result);
            renderNotes();
        });
    }

    private void reloadNotes() {
        databaseExecutor.execute(
                this::loadNotesFromDatabase
        );
    }

    private void renderNotes() {
        if (notesContainer == null) return;

        notesContainer.removeAllViews();

        String query = searchInput.getText()
                .toString().trim().toLowerCase(Locale.ROOT);

        int shown = 0;

        for (Note note : notes) {
            String title = note.title.toLowerCase(Locale.ROOT);
            String body = note.content.toLowerCase(Locale.ROOT);

            if (!title.contains(query) && !body.contains(query)) {
                continue;
            }

            shown++;
            addNoteCard(note);
        }

        noteCount.setText(
                query.isEmpty()
                        ? notes.size() + " saved"
                        : shown + " found"
        );

        if (shown == 0) {
            TextView empty = text(
                    query.isEmpty()
                            ? "No notes yet.\nCreate your first note above."
                            : "No notes match your search.",
                    14,
                    mutedColor,
                    false
            );

            empty.setGravity(Gravity.CENTER);
            empty.setPadding(
                    dp(18), dp(36), dp(18), dp(36)
            );
            empty.setBackground(
                    background(
                            cardColor,
                            20,
                            darkMode ? 0xFF37415C : 0xFFE9E4F5
                    )
            );

            notesContainer.addView(empty);
        }
    }

    private void addNoteCard(Note note) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(
                dp(17), dp(16), dp(17), dp(16)
        );

        card.setBackground(background(
                cardColor,
                20,
                darkMode ? 0xFF3C4563 : 0xFFEAE5F6
        ));
        card.setElevation(dp(2));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(-1, -2);
        cardParams.bottomMargin = dp(13);

        notesContainer.addView(card, cardParams);

        TextView heading =
                text(note.title, 17, textColor, true);
        card.addView(heading);

        String preview = note.content.replace('\n', ' ').trim();

        TextView body =
                text(preview, 13, mutedColor, false);
        body.setMaxLines(2);
        body.setEllipsize(
                android.text.TextUtils.TruncateAt.END
        );

        LinearLayout.LayoutParams bodyParams =
                new LinearLayout.LayoutParams(-1, -2);
        bodyParams.topMargin = dp(7);
        card.addView(body, bodyParams);

        String updated = new SimpleDateFormat(
                "dd MMM yyyy · hh:mm a",
                Locale.getDefault()
        ).format(new Date(note.updatedAt));

        TextView footer = text(
                updated + "     ↗",
                11,
                darkMode ? 0xFFC0A9FF : 0xFF7653C9,
                true
        );

        LinearLayout.LayoutParams footerParams =
                new LinearLayout.LayoutParams(-1, -2);
        footerParams.topMargin = dp(14);
        card.addView(footer, footerParams);

        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> openEditor(note));
    }

    private void openEditor(Note existing) {

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(
                dp(18), dp(8), dp(18), dp(4)
        );

        EditText title = new EditText(this);
        title.setHint("Note title");
        title.setSingleLine(true);
        title.setTextSize(16);
        title.setTextColor(textColor);
        title.setHintTextColor(mutedColor);
        title.setBackground(background(
                inputColor, 12, Color.TRANSPARENT
        ));
        title.setPadding(dp(12), 0, dp(12), 0);

        form.addView(
                title,
                new LinearLayout.LayoutParams(-1, dp(52))
        );

        EditText content = new EditText(this);
        content.setHint("Write your notes here...");
        content.setTextSize(15);
        content.setTextColor(textColor);
        content.setHintTextColor(mutedColor);
        content.setGravity(Gravity.TOP | Gravity.START);
        content.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT |
                        android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
        );
        content.setBackground(background(
                inputColor, 12, Color.TRANSPARENT
        ));
        content.setPadding(
                dp(12), dp(12), dp(12), dp(12)
        );

        LinearLayout.LayoutParams contentParams =
                new LinearLayout.LayoutParams(-1, dp(210));
        contentParams.topMargin = dp(12);

        form.addView(content, contentParams);

        if (existing != null) {
            title.setText(existing.title);
            content.setText(existing.content);
        }

        AlertDialog.Builder builder =
                new AlertDialog.Builder(this)
                        .setTitle(
                                existing == null
                                        ? "Create a note"
                                        : "Edit note"
                        )
                        .setView(form)
                        .setPositiveButton("Save", null)
                        .setNegativeButton("Cancel", null);

        if (existing != null) {
            builder.setNeutralButton(
                    "Delete",
                    (dialog, which) -> confirmDelete(existing)
            );
        }

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(ignored ->
                dialog.getButton(
                        AlertDialog.BUTTON_POSITIVE
                ).setOnClickListener(v -> {

                    String noteTitle = title.getText()
                            .toString().trim();

                    String noteBody = content.getText()
                            .toString().trim();

                    if (noteTitle.isEmpty()) {
                        title.setError("Enter a title");
                        return;
                    }

                    if (noteBody.isEmpty()) {
                        content.setError("Write some content");
                        return;
                    }

                    dialog.dismiss();

                    databaseExecutor.execute(() -> {
                        try {
                            ContentValues values =
                                    new ContentValues();

                            values.put("title", noteTitle);
                            values.put("content", noteBody);
                            values.put(
                                    "updated_at",
                                    System.currentTimeMillis()
                            );

                            SQLiteDatabase writable =
                                    database.getWritableDatabase();

                            if (existing == null) {
                                writable.insertOrThrow(
                                        "notes", null, values
                                );
                            } else {
                                writable.update(
                                        "notes",
                                        values,
                                        "id=?",
                                        new String[]{
                                                String.valueOf(existing.id)
                                        }
                                );
                            }

                            loadNotesFromDatabase();

                        } catch (Exception e) {
                            runOnUiThread(() ->
                                    Toast.makeText(
                                            this,
                                            "Unable to save note",
                                            Toast.LENGTH_LONG
                                    ).show()
                            );
                        }
                    });
                })
        );

        dialog.show();
    }

    private void confirmDelete(Note note) {
        new AlertDialog.Builder(this)
                .setTitle("Delete this note?")
                .setMessage(
                        "This permanently deletes \"" +
                                note.title + "\"."
                )
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) ->
                        databaseExecutor.execute(() -> {
                            database.getWritableDatabase().delete(
                                    "notes",
                                    "id=?",
                                    new String[]{
                                            String.valueOf(note.id)
                                    }
                            );

                            loadNotesFromDatabase();
                        })
                )
                .show();
    }

    @Override
    protected void onDestroy() {
        databaseExecutor.execute(database::close);
        databaseExecutor.shutdown();
        super.onDestroy();
    }
}
