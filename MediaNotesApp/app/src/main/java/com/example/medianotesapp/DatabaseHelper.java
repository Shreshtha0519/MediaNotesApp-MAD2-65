package com.example.medianotesapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Roll No: 65
    private static final String DATABASE_NAME = "NotesDB_65";
    private static final String TABLE_NAME    = "notes_65";
    private static final int    DB_VERSION    = 1;

    // Column names
    public static final String COL_ID          = "id";
    public static final String COL_TITLE       = "title";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_IMAGE_PATH  = "image_path";
    public static final String COL_DATE        = "date";
    public static final String COL_PRIORITY    = "priority";   // 65 % 4 = 1 → priority

    // CREATE TABLE statement
    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_NAME + " (" +
                    COL_ID          + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_TITLE       + " TEXT NOT NULL, "                     +
                    COL_DESCRIPTION + " TEXT, "                              +
                    COL_IMAGE_PATH  + " TEXT, "                              +
                    COL_DATE        + " TEXT, "                              +
                    COL_PRIORITY    + " TEXT"                                +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // ─── INSERT ───────────────────────────────────────────────────────────────

    public long insertNote(String title, String description,
                           String imagePath, String date, String priority) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE,       title);
        cv.put(COL_DESCRIPTION, description);
        cv.put(COL_IMAGE_PATH,  imagePath);
        cv.put(COL_DATE,        date);
        cv.put(COL_PRIORITY,    priority);
        long result = db.insert(TABLE_NAME, null, cv);
        db.close();
        return result;   // returns -1 if insert failed
    }

    // ─── READ ALL ─────────────────────────────────────────────────────────────

    public List<Note> getAllNotes() {
        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_NAME,
                null,          // all columns
                null, null,    // no WHERE clause
                null, null,
                COL_DATE + " DESC"   // newest first
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Note note = new Note();
                note.setId         (cursor.getInt   (cursor.getColumnIndexOrThrow(COL_ID)));
                note.setTitle      (cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)));
                note.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)));
                note.setImagePath  (cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGE_PATH)));
                note.setDate       (cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)));
                note.setPriority   (cursor.getString(cursor.getColumnIndexOrThrow(COL_PRIORITY)));
                notes.add(note);
            } while (cursor.moveToNext());
            cursor.close();
        }

        db.close();
        return notes;
    }

    // ─── COUNT ────────────────────────────────────────────────────────────────

    public int getNoteCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_NAME, null);
        int count = 0;
        if (cursor != null) {
            cursor.moveToFirst();
            count = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return count;
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────

    public boolean deleteNote(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_NAME, COL_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }
}