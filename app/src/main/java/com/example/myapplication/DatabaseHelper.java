package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "FitTrack.db";
    private static final int DATABASE_VERSION = 2;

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
                COL_CATEGORY + " TEXT, " +
                COL_DURATION + " INTEGER NOT NULL, " +
                COL_DATE + " TEXT NOT NULL, " +
                COL_NOTES + " TEXT)";

        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WORKOUTS);
        onCreate(db);
    }

    // Insert a workout (full schema)
    public long addWorkout(String exercise, String category, int duration, String date, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_EXERCISE, exercise);
        values.put(COL_CATEGORY, category != null ? category : "General");
        values.put(COL_DURATION, duration);
        values.put(COL_DATE, date);
        values.put(COL_NOTES, notes != null ? notes : "");

        long id = db.insert(TABLE_WORKOUTS, null, values);
        db.close();
        return id;
    }

    // Convenience overload matching legacy signature
    public boolean addWorkout(String exercise, int duration, String date) {
        return addWorkout(exercise, "General", duration, date, "") != -1;
    }

    // Retrieve all workout records as WorkoutRecord objects
    public ArrayList<WorkoutRecord> getAllWorkoutRecords() {
        ArrayList<WorkoutRecord> workoutList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_WORKOUTS + " ORDER BY " + COL_ID + " DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
                String exercise = cursor.getString(cursor.getColumnIndexOrThrow(COL_EXERCISE));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY));
                int duration = cursor.getInt(cursor.getColumnIndexOrThrow(COL_DURATION));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE));
                String notes = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTES));

                workoutList.add(new WorkoutRecord(id, exercise, category, duration, date, notes));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return workoutList;
    }

    // Legacy method returning formatted string list
    public ArrayList<String> getAllWorkouts() {
        ArrayList<String> workoutList = new ArrayList<>();
        ArrayList<WorkoutRecord> records = getAllWorkoutRecords();

        for (WorkoutRecord r : records) {
            String workout = "ID: " + r.getId() +
                    "\nExercise: " + r.getExercise() +
                    "\nCategory: " + r.getCategory() +
                    "\nDuration: " + r.getDuration() + " minutes" +
                    "\nDate: " + r.getDate() +
                    (r.getNotes() != null && !r.getNotes().isEmpty() ? "\nNotes: " + r.getNotes() : "");
            workoutList.add(workout);
        }

        return workoutList;
    }

    // Retrieve a single workout record
    public WorkoutRecord getWorkoutById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_WORKOUTS,
                null,
                COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null
        );

        WorkoutRecord record = null;
        if (cursor != null && cursor.moveToFirst()) {
            String exercise = cursor.getString(cursor.getColumnIndexOrThrow(COL_EXERCISE));
            String category = cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY));
            int duration = cursor.getInt(cursor.getColumnIndexOrThrow(COL_DURATION));
            String date = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE));
            String notes = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTES));

            record = new WorkoutRecord(id, exercise, category, duration, date, notes);
            cursor.close();
        }
        db.close();
        return record;
    }

    // Update a workout record
    public boolean updateWorkout(int id, String exercise, String category, int duration, String date, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_EXERCISE, exercise);
        values.put(COL_CATEGORY, category);
        values.put(COL_DURATION, duration);
        values.put(COL_DATE, date);
        values.put(COL_NOTES, notes);

        int rows = db.update(TABLE_WORKOUTS, values, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    // Delete a workout record
    public boolean deleteWorkout(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(
                TABLE_WORKOUTS,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );
        db.close();
        return result > 0;
    }

    // Count saved workouts
    public int getWorkoutCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_WORKOUTS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    // Get total duration of all workouts in minutes
    public int getTotalDuration() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_DURATION + ") FROM " + TABLE_WORKOUTS, null);
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return total;
    }
}
