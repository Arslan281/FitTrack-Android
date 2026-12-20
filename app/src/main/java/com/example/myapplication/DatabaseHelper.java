
package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "FitTrack.db";
    private static final int DATABASE_VERSION = 3;

    public static final String TABLE_WORKOUTS = "workouts";

    public static final String COL_ID = "id";
    public static final String COL_EXERCISE = "exercise";
    public static final String COL_CATEGORY = "category";
    public static final String COL_DURATION = "duration";
    public static final String COL_DATE = "date";
    public static final String COL_NOTES = "notes";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_WORKOUTS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_EXERCISE + " TEXT NOT NULL, " +
                COL_CATEGORY + " TEXT DEFAULT 'General', " +
                COL_DURATION + " INTEGER NOT NULL, " +
                COL_DATE + " TEXT NOT NULL, " +
                COL_NOTES + " TEXT DEFAULT '')";

        db.execSQL(createTable);
    }

    // Safe database upgrade without deleting saved workouts
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        if (!tableExists(db, TABLE_WORKOUTS)) {
            onCreate(db);
            return;
        }

        if (!columnExists(db, COL_EXERCISE)) {
            db.execSQL("ALTER TABLE " + TABLE_WORKOUTS +
                    " ADD COLUMN " + COL_EXERCISE +
                    " TEXT NOT NULL DEFAULT ''");
        }

        if (!columnExists(db, COL_CATEGORY)) {
            db.execSQL("ALTER TABLE " + TABLE_WORKOUTS +
                    " ADD COLUMN " + COL_CATEGORY +
                    " TEXT DEFAULT 'General'");
        }

        if (!columnExists(db, COL_DURATION)) {
            db.execSQL("ALTER TABLE " + TABLE_WORKOUTS +
                    " ADD COLUMN " + COL_DURATION +
                    " INTEGER NOT NULL DEFAULT 0");
        }

        if (!columnExists(db, COL_DATE)) {
            db.execSQL("ALTER TABLE " + TABLE_WORKOUTS +
                    " ADD COLUMN " + COL_DATE +
                    " TEXT NOT NULL DEFAULT ''");
        }

        if (!columnExists(db, COL_NOTES)) {
            db.execSQL("ALTER TABLE " + TABLE_WORKOUTS +
                    " ADD COLUMN " + COL_NOTES +
                    " TEXT DEFAULT ''");
        }
    }

    private boolean tableExists(SQLiteDatabase db, String tableName) {
        try (Cursor cursor = db.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table' AND name=?",
                new String[]{tableName})) {
            return cursor.moveToFirst();
        }
    }

    private boolean columnExists(SQLiteDatabase db, String columnName) {
        try (Cursor cursor = db.rawQuery(
                "PRAGMA table_info(" + TABLE_WORKOUTS + ")", null)) {

            while (cursor.moveToNext()) {
                if (columnName.equals(cursor.getString(
                        cursor.getColumnIndexOrThrow("name")))) {
                    return true;
                }
            }
        }
        return false;
    }

    // INSERT
    public long addWorkout(String exercise, String category,
                           int duration, String date, String notes) {

        if (exercise == null || exercise.trim().isEmpty()
                || duration <= 0 || date == null || date.trim().isEmpty()) {
            return -1;
        }

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_EXERCISE, exercise.trim());
        values.put(COL_CATEGORY,
                category == null || category.trim().isEmpty()
                        ? "General" : category.trim());
        values.put(COL_DURATION, duration);
        values.put(COL_DATE, date);
        values.put(COL_NOTES, notes == null ? "" : notes);

        return db.insert(TABLE_WORKOUTS, null, values);
    }

    // Legacy INSERT method
    public boolean addWorkout(String exercise, int duration, String date) {
        return addWorkout(exercise, "General", duration, date, "") != -1;
    }

    // READ ALL
    public ArrayList<WorkoutRecord> getAllWorkoutRecords() {

        ArrayList<WorkoutRecord> workoutList = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_WORKOUTS +
                        " ORDER BY " + COL_ID + " DESC", null)) {

            while (cursor.moveToNext()) {

                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
                String exercise = cursor.getString(
                        cursor.getColumnIndexOrThrow(COL_EXERCISE));
                String category = cursor.getString(
                        cursor.getColumnIndexOrThrow(COL_CATEGORY));
                int duration = cursor.getInt(
                        cursor.getColumnIndexOrThrow(COL_DURATION));
                String date = cursor.getString(
                        cursor.getColumnIndexOrThrow(COL_DATE));
                String notes = cursor.getString(
                        cursor.getColumnIndexOrThrow(COL_NOTES));

                workoutList.add(new WorkoutRecord(
                        id, exercise, category, duration, date, notes));
            }
        }

        return workoutList;
    }

    // READ ALL - Legacy formatted strings
    public ArrayList<String> getAllWorkouts() {

        ArrayList<String> workoutList = new ArrayList<>();

        for (WorkoutRecord record : getAllWorkoutRecords()) {

            String workout = "ID: " + record.getId() +
                    "\nExercise: " + record.getExercise() +
                    "\nCategory: " + record.getCategory() +
                    "\nDuration: " + record.getDuration() + " minutes" +
                    "\nDate: " + record.getDate();

            if (record.getNotes() != null &&
                    !record.getNotes().isEmpty()) {
                workout += "\nNotes: " + record.getNotes();
            }

            workoutList.add(workout);
        }

        return workoutList;
    }

    // READ ONE
    public WorkoutRecord getWorkoutById(int id) {

        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.query(
                TABLE_WORKOUTS,
                null,
                COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null)) {

            if (cursor.moveToFirst()) {

                String exercise = cursor.getString(
                        cursor.getColumnIndexOrThrow(COL_EXERCISE));
                String category = cursor.getString(
                        cursor.getColumnIndexOrThrow(COL_CATEGORY));
                int duration = cursor.getInt(
                        cursor.getColumnIndexOrThrow(COL_DURATION));
                String date = cursor.getString(
                        cursor.getColumnIndexOrThrow(COL_DATE));
                String notes = cursor.getString(
                        cursor.getColumnIndexOrThrow(COL_NOTES));

                return new WorkoutRecord(
                        id, exercise, category, duration, date, notes);
            }
        }

        return null;
    }

    // UPDATE
    public boolean updateWorkout(int id, String exercise,
                                 String category, int duration,
                                 String date, String notes) {

        if (exercise == null || exercise.trim().isEmpty()
                || duration <= 0 || date == null || date.trim().isEmpty()) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_EXERCISE, exercise.trim());
        values.put(COL_CATEGORY,
                category == null || category.trim().isEmpty()
                        ? "General" : category.trim());
        values.put(COL_DURATION, duration);
        values.put(COL_DATE, date);
        values.put(COL_NOTES, notes == null ? "" : notes);

        int rows = db.update(
                TABLE_WORKOUTS,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );

        return rows > 0;
    }

    // DELETE
    public boolean deleteWorkout(int id) {

        SQLiteDatabase db = getWritableDatabase();

        int rows = db.delete(
                TABLE_WORKOUTS,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );

        return rows > 0;
    }

    // COUNT
    public int getWorkoutCount() {

        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_WORKOUTS, null)) {

            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }

        return 0;
    }

    // TOTAL DURATION
    public int getTotalDuration() {

        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.rawQuery(
                "SELECT COALESCE(SUM(" + COL_DURATION + "), 0) FROM " +
                        TABLE_WORKOUTS, null)) {

            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }

        return 0;
    }
}
