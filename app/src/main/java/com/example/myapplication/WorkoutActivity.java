package com.example.myapplication;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class WorkoutActivity extends AppCompatActivity implements WorkoutHistoryAdapter.OnRecordActionListener {

    int completedSets = 0;
    final int totalSets = 5;

    TextView exerciseName, exerciseDetails, progressText;
    ProgressBar workoutProgress;
    RadioGroup exerciseGroup;
    Button completeButton, saveDbButton, resetWorkoutButton, backDashboardButton, addCustomWorkoutButton;

    TextView sqliteSummaryText, sqliteEmptyStateText;
    RecyclerView sqliteRecyclerView;

    DatabaseHelper databaseHelper;
    WorkoutHistoryAdapter adapter;
    ArrayList<WorkoutRecord> workoutRecords = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout);

        databaseHelper = new DatabaseHelper(this);

        exerciseName = findViewById(R.id.exerciseName);
        exerciseDetails = findViewById(R.id.exerciseDetails);
        progressText = findViewById(R.id.progressText);
        workoutProgress = findViewById(R.id.workoutProgress);
        exerciseGroup = findViewById(R.id.exerciseGroup);

        completeButton = findViewById(R.id.completeButton);
        saveDbButton = findViewById(R.id.saveDbButton);
        resetWorkoutButton = findViewById(R.id.resetWorkoutButton);
        backDashboardButton = findViewById(R.id.backDashboardButton);
        addCustomWorkoutButton = findViewById(R.id.addCustomWorkoutButton);

        sqliteSummaryText = findViewById(R.id.sqliteSummaryText);
        sqliteEmptyStateText = findViewById(R.id.sqliteEmptyStateText);
        sqliteRecyclerView = findViewById(R.id.sqliteRecyclerView);

        sqliteRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new WorkoutHistoryAdapter(workoutRecords, this);
        sqliteRecyclerView.setAdapter(adapter);

        exerciseGroup.setOnCheckedChangeListener((group, checkedId) -> {

            if (checkedId == R.id.pushupRadio) {
                exerciseName.setText("Push-ups");
                exerciseDetails.setText("10 repetitions per set");
            } else if (checkedId == R.id.squatRadio) {
                exerciseName.setText("Squats");
                exerciseDetails.setText("15 repetitions per set");
            } else if (checkedId == R.id.plankRadio) {
                exerciseName.setText("Plank");
                exerciseDetails.setText("Hold for 30 seconds per set");
            }

            completedSets = 0;
            updateProgress();
        });

        completeButton.setOnClickListener(v -> {

            if (completedSets < totalSets) {
                completedSets++;
                updateProgress();

                if (completedSets == totalSets) {
                    Toast.makeText(this,
                            "Workout Completed! Great Job!",
                            Toast.LENGTH_LONG).show();
                }
            }
        });

        saveDbButton.setOnClickListener(v -> saveCurrentSessionToDb());

        resetWorkoutButton.setOnClickListener(v -> {
            completedSets = 0;
            updateProgress();
            Toast.makeText(this,
                    "Workout Reset",
                    Toast.LENGTH_SHORT).show();
        });

        addCustomWorkoutButton.setOnClickListener(v -> showAddCustomWorkoutDialog());

        backDashboardButton.setOnClickListener(v -> finish());

        updateProgress();
        loadWorkoutRecordsFromDb();
    }

    private void updateProgress() {
        progressText.setText(completedSets + " / " + totalSets + " Sets");
        workoutProgress.setProgress(completedSets);
        completeButton.setEnabled(completedSets < totalSets);
    }

    private void saveCurrentSessionToDb() {
        String name = exerciseName.getText().toString();
        String category = "Strength";
        if (name.equalsIgnoreCase("Plank")) {
            category = "Core";
        }

        int duration = completedSets * 3; // Estimated minutes
        if (duration <= 0) {
            duration = 5; // Default minimum duration
        }

        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String notes = completedSets + " / " + totalSets + " sets completed";

        long result = databaseHelper.addWorkout(name, category, duration, date, notes);
        if (result != -1) {
            Toast.makeText(this, "Saved to SQLite Database!", Toast.LENGTH_SHORT).show();
            loadWorkoutRecordsFromDb();
        } else {
            Toast.makeText(this, "Failed to save workout to SQLite.", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadWorkoutRecordsFromDb() {
        workoutRecords = databaseHelper.getAllWorkoutRecords();
        int count = databaseHelper.getWorkoutCount();
        int totalDuration = databaseHelper.getTotalDuration();

        sqliteSummaryText.setText("Total Workouts: " + count + " | Total Duration: " + totalDuration + " mins");

        if (workoutRecords.isEmpty()) {
            sqliteEmptyStateText.setVisibility(View.VISIBLE);
            sqliteRecyclerView.setVisibility(View.GONE);
        } else {
            sqliteEmptyStateText.setVisibility(View.GONE);
            sqliteRecyclerView.setVisibility(View.VISIBLE);
            adapter.updateData(workoutRecords);
        }
    }

    private void showAddCustomWorkoutDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 20);

        final EditText nameInput = new EditText(this);
        nameInput.setHint("Exercise Name (e.g. Bench Press)");
        layout.addView(nameInput);

        final EditText categoryInput = new EditText(this);
        categoryInput.setHint("Category (e.g. Strength, Cardio)");
        layout.addView(categoryInput);

        final EditText durationInput = new EditText(this);
        durationInput.setHint("Duration in minutes (e.g. 20)");
        durationInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(durationInput);

        final EditText notesInput = new EditText(this);
        notesInput.setHint("Notes (Optional)");
        layout.addView(notesInput);

        new AlertDialog.Builder(this)
                .setTitle("Log Custom Workout (SQLite)")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = nameInput.getText().toString().trim();
                    String category = categoryInput.getText().toString().trim();
                    String durationStr = durationInput.getText().toString().trim();
                    String notes = notesInput.getText().toString().trim();

                    if (name.isEmpty()) {
                        Toast.makeText(this, "Please enter exercise name", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int duration = 15;
                    if (!durationStr.isEmpty()) {
                        try {
                            duration = Integer.parseInt(durationStr);
                        } catch (NumberFormatException ignored) {}
                    }

                    if (category.isEmpty()) category = "General";

                    String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

                    long id = databaseHelper.addWorkout(name, category, duration, date, notes);
                    if (id != -1) {
                        Toast.makeText(this, "Workout logged to SQLite!", Toast.LENGTH_SHORT).show();
                        loadWorkoutRecordsFromDb();
                    } else {
                        Toast.makeText(this, "Database Error: Failed to save.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onEdit(WorkoutRecord record) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 20);

        final EditText nameInput = new EditText(this);
        nameInput.setText(record.getExercise());
        layout.addView(nameInput);

        final EditText categoryInput = new EditText(this);
        categoryInput.setText(record.getCategory());
        layout.addView(categoryInput);

        final EditText durationInput = new EditText(this);
        durationInput.setText(String.valueOf(record.getDuration()));
        durationInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(durationInput);

        final EditText notesInput = new EditText(this);
        notesInput.setText(record.getNotes());
        layout.addView(notesInput);

        new AlertDialog.Builder(this)
                .setTitle("Edit SQLite Record #" + record.getId())
                .setView(layout)
                .setPositiveButton("Update", (dialog, which) -> {
                    String name = nameInput.getText().toString().trim();
                    String category = categoryInput.getText().toString().trim();
                    String durationStr = durationInput.getText().toString().trim();
                    String notes = notesInput.getText().toString().trim();

                    if (name.isEmpty()) {
                        Toast.makeText(this, "Exercise name cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int duration = record.getDuration();
                    if (!durationStr.isEmpty()) {
                        try {
                            duration = Integer.parseInt(durationStr);
                        } catch (NumberFormatException ignored) {}
                    }

                    boolean updated = databaseHelper.updateWorkout(record.getId(), name, category, duration, record.getDate(), notes);
                    if (updated) {
                        Toast.makeText(this, "Record updated!", Toast.LENGTH_SHORT).show();
                        loadWorkoutRecordsFromDb();
                    } else {
                        Toast.makeText(this, "Failed to update record.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDelete(WorkoutRecord record) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Workout Record")
                .setMessage("Are you sure you want to delete '" + record.getExercise() + "' from SQLite database?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean deleted = databaseHelper.deleteWorkout(record.getId());
                    if (deleted) {
                        Toast.makeText(this, "Record deleted from SQLite!", Toast.LENGTH_SHORT).show();
                        loadWorkoutRecordsFromDb();
                    } else {
                        Toast.makeText(this, "Failed to delete record.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
