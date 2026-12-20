
package com.example.myapplication;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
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

public class WorkoutActivity extends AppCompatActivity
        implements WorkoutHistoryAdapter.OnRecordActionListener {

    private int completedSets = 0;
    private final int totalSets = 5;

    private TextView exerciseName;
    private TextView exerciseDetails;
    private TextView progressText;
    private TextView sqliteSummaryText;
    private TextView sqliteEmptyStateText;

    private ProgressBar workoutProgress;
    private RadioGroup exerciseGroup;

    private Button completeButton;
    private Button saveDbButton;
    private Button resetWorkoutButton;
    private Button backDashboardButton;
    private Button addCustomWorkoutButton;

    private RecyclerView sqliteRecyclerView;

    private DatabaseHelper databaseHelper;
    private WorkoutHistoryAdapter adapter;

    private ArrayList<WorkoutRecord> workoutRecords = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout);

        databaseHelper = new DatabaseHelper(this);

        initializeViews();
        setupRecyclerView();
        setupExerciseSelection();
        setupButtons();

        updateProgress();
        loadWorkoutRecordsFromDb();
    }

    private void initializeViews() {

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

    }

    private void setupRecyclerView() {

        sqliteRecyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new WorkoutHistoryAdapter(
                workoutRecords,
                this
        );

        sqliteRecyclerView.setAdapter(adapter);
    }

    private void setupExerciseSelection() {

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
    }

    private void setupButtons() {

        completeButton.setOnClickListener(v -> {

            if (completedSets < totalSets) {

                completedSets++;
                updateProgress();

                if (completedSets == totalSets) {

                    Toast.makeText(
                            this,
                            "Workout Completed! Great Job!",
                            Toast.LENGTH_LONG
                    ).show();
                }
            }
        });

        saveDbButton.setOnClickListener(v ->
                saveCurrentSessionToDb()
        );

        resetWorkoutButton.setOnClickListener(v -> {

            completedSets = 0;
            updateProgress();

            Toast.makeText(
                    this,
                    "Workout Reset",
                    Toast.LENGTH_SHORT
            ).show();
        });

        addCustomWorkoutButton.setOnClickListener(v ->
                showAddCustomWorkoutDialog()
        );

        backDashboardButton.setOnClickListener(v ->
                finish()
        );
    }

    private void updateProgress() {

        progressText.setText(
                completedSets + " / " + totalSets + " Sets"
        );

        workoutProgress.setMax(totalSets);
        workoutProgress.setProgress(completedSets);

        completeButton.setEnabled(
                completedSets < totalSets
        );
    }

    private String getCurrentDate() {

        return new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
        ).format(new Date());
    }

    // SAVE CURRENT WORKOUT SESSION

    private void saveCurrentSessionToDb() {

        String name = exerciseName.getText().toString();

        if (name.trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "Please select an exercise first.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (completedSets == 0) {

            Toast.makeText(
                    this,
                    "Complete at least one set before saving.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String category = name.equalsIgnoreCase("Plank")
                ? "Core" : "Strength";

        int duration = completedSets * 3;

        String notes = completedSets + " / " +
                totalSets + " sets completed";

        long result = databaseHelper.addWorkout(
                name,
                category,
                duration,
                getCurrentDate(),
                notes
        );

        if (result != -1) {

            Toast.makeText(
                    this,
                    "Workout saved to SQLite!",
                    Toast.LENGTH_SHORT
            ).show();

            loadWorkoutRecordsFromDb();

        } else {

            Toast.makeText(
                    this,
                    "Failed to save workout.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // LOAD SQLITE RECORDS

    private void loadWorkoutRecordsFromDb() {

        workoutRecords = databaseHelper.getAllWorkoutRecords();

        int count = databaseHelper.getWorkoutCount();
        int totalDuration = databaseHelper.getTotalDuration();

        sqliteSummaryText.setText(
                "Total Workouts: " + count +
                        " | Total Duration: " + totalDuration + " mins"
        );

        if (workoutRecords.isEmpty()) {

            sqliteEmptyStateText.setVisibility(View.VISIBLE);
            sqliteRecyclerView.setVisibility(View.GONE);

        } else {

            sqliteEmptyStateText.setVisibility(View.GONE);
            sqliteRecyclerView.setVisibility(View.VISIBLE);

            adapter.updateData(workoutRecords);
        }
    }

    // ADD CUSTOM WORKOUT

    private void showAddCustomWorkoutDialog() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 20);

        EditText nameInput = new EditText(this);
        nameInput.setHint("Exercise Name");
        layout.addView(nameInput);

        EditText categoryInput = new EditText(this);
        categoryInput.setHint("Category");
        layout.addView(categoryInput);

        EditText durationInput = new EditText(this);
        durationInput.setHint("Duration in minutes");
        durationInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        layout.addView(durationInput);

        EditText notesInput = new EditText(this);
        notesInput.setHint("Notes (Optional)");
        layout.addView(notesInput);

        new AlertDialog.Builder(this)
                .setTitle("Add Custom Workout")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {

                    String name = nameInput.getText().toString().trim();
                    String category = categoryInput.getText().toString().trim();
                    String durationText = durationInput.getText().toString().trim();
                    String notes = notesInput.getText().toString().trim();

                    if (name.isEmpty()) {

                        Toast.makeText(
                                this,
                                "Enter exercise name.",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    if (durationText.isEmpty()) {

                        Toast.makeText(
                                this,
                                "Enter workout duration.",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    int duration;

                    try {

                        duration = Integer.parseInt(durationText);

                    } catch (NumberFormatException e) {

                        Toast.makeText(
                                this,
                                "Invalid duration.",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    if (duration <= 0) {

                        Toast.makeText(
                                this,
                                "Duration must be greater than zero.",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    if (category.isEmpty()) {
                        category = "General";
                    }

                    long result = databaseHelper.addWorkout(
                            name,
                            category,
                            duration,
                            getCurrentDate(),
                            notes
                    );

                    if (result != -1) {

                        Toast.makeText(
                                this,
                                "Custom workout saved!",
                                Toast.LENGTH_SHORT
                        ).show();

                        loadWorkoutRecordsFromDb();

                    } else {

                        Toast.makeText(
                                this,
                                "Database error.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // EDIT WORKOUT RECORD

    @Override
    public void onEdit(WorkoutRecord record) {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 20);

        EditText nameInput = new EditText(this);
        nameInput.setText(record.getExercise());
        nameInput.setHint("Exercise Name");
        layout.addView(nameInput);

        EditText categoryInput = new EditText(this);
        categoryInput.setText(record.getCategory());
        categoryInput.setHint("Category");
        layout.addView(categoryInput);

        EditText durationInput = new EditText(this);
        durationInput.setText(String.valueOf(record.getDuration()));
        durationInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        durationInput.setHint("Duration");
        layout.addView(durationInput);

        EditText notesInput = new EditText(this);
        notesInput.setText(record.getNotes());
        notesInput.setHint("Notes");
        layout.addView(notesInput);

        new AlertDialog.Builder(this)
                .setTitle("Edit Workout #" + record.getId())
                .setView(layout)
                .setPositiveButton("Update", (dialog, which) -> {

                    String name = nameInput.getText().toString().trim();
                    String category = categoryInput.getText().toString().trim();
                    String durationText = durationInput.getText().toString().trim();
                    String notes = notesInput.getText().toString().trim();

                    if (name.isEmpty() || durationText.isEmpty()) {

                        Toast.makeText(
                                this,
                                "Name and duration are required.",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    int duration;

                    try {

                        duration = Integer.parseInt(durationText);

                    } catch (NumberFormatException e) {

                        Toast.makeText(
                                this,
                                "Invalid duration.",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    if (duration <= 0) {

                        Toast.makeText(
                                this,
                                "Duration must be greater than zero.",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    boolean updated = databaseHelper.updateWorkout(
                            record.getId(),
                            name,
                            category,
                            duration,
                            record.getDate(),
                            notes
                    );

                    if (updated) {

                        Toast.makeText(
                                this,
                                "Workout updated!",
                                Toast.LENGTH_SHORT
                        ).show();

                        loadWorkoutRecordsFromDb();

                    } else {

                        Toast.makeText(
                                this,
                                "Update failed.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // DELETE WORKOUT RECORD

    @Override
    public void onDelete(WorkoutRecord record) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Workout")
                .setMessage(
                        "Delete '" + record.getExercise() +
                                "' from your workout history?"
                )
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted = databaseHelper.deleteWorkout(
                            record.getId()
                    );

                    if (deleted) {

                        Toast.makeText(
                                this,
                                "Workout deleted!",
                                Toast.LENGTH_SHORT
                        ).show();

                        loadWorkoutRecordsFromDb();

                    } else {

                        Toast.makeText(
                                this,
                                "Delete failed.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // REFRESH WHEN RETURNING TO SCREEN

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && sqliteRecyclerView != null) {
            loadWorkoutRecordsFromDb();
        }
    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) {
            databaseHelper.close();
        }

        super.onDestroy();
    }
}
