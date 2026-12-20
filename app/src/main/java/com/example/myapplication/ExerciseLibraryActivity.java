package com.example.myapplication;

import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class ExerciseLibraryActivity extends AppCompatActivity {

    ListView workoutList;
    ArrayList<WorkoutItem> workouts;
    WorkoutAdapter adapter;

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v,
                                    ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);

        menu.setHeaderTitle("Exercise Options");
        menu.add(0, 1, 0, "View Details");
        menu.add(0, 2, 1, "Delete Exercise");
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {

        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();

        if (info != null) {
            int position = info.position;

            if (item.getItemId() == 1) {
                WorkoutItem selectedWorkout = workouts.get(position);

                Toast.makeText(this,
                        selectedWorkout.getName() + ": " +
                                selectedWorkout.getDescription(),
                        Toast.LENGTH_LONG).show();

                return true;

            } else if (item.getItemId() == 2) {
                workouts.remove(position);
                adapter.notifyDataSetChanged();

                Toast.makeText(this,
                        "Exercise Deleted",
                        Toast.LENGTH_SHORT).show();

                return true;
            }
        }

        return super.onContextItemSelected(item);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exercise_library);

        workoutList = findViewById(R.id.workoutList);
        if (workoutList != null) {
            registerForContextMenu(workoutList);

            workouts = WorkoutData.getWorkouts();

            adapter = new WorkoutAdapter(this, workouts);

            workoutList.setAdapter(adapter);

            workoutList.setOnItemClickListener((parent, view, position, id) -> {
                WorkoutItem selectedWorkout = workouts.get(position);

                Toast.makeText(
                        this,
                        selectedWorkout.getName() + ": " +
                                selectedWorkout.getDescription(),
                        Toast.LENGTH_SHORT
                ).show();
            });
        }
    }
}
