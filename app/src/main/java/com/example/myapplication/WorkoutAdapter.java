
package com.example.myapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class WorkoutAdapter extends ArrayAdapter<WorkoutItem> {

    public WorkoutAdapter(Context context, ArrayList<WorkoutItem> workouts) {
        super(context, 0, workouts);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.row_workout, parent, false);
        }

        WorkoutItem workout = getItem(position);

        TextView name = convertView.findViewById(R.id.rowWorkoutName);
        TextView category = convertView.findViewById(R.id.rowWorkoutCategory);
        TextView duration = convertView.findViewById(R.id.rowWorkoutDuration);
        ImageButton menuButton = convertView.findViewById(R.id.workoutMenuButton);

        if (workout != null) {
            name.setText(workout.getName());
            category.setText(workout.getCategory());
            duration.setText(workout.getDuration());
        }

        menuButton.setOnClickListener(v -> {

            PopupMenu popup = new PopupMenu(getContext(), menuButton);

            popup.getMenuInflater().inflate(
                    R.menu.workout_popup_menu,
                    popup.getMenu()
            );

            popup.setOnMenuItemClickListener(item -> {

                if (item.getItemId() == R.id.popup_view) {

                    Toast.makeText(
                            getContext(),
                            workout.getName() + ": " + workout.getDescription(),
                            Toast.LENGTH_LONG
                    ).show();

                    return true;

                } else if (item.getItemId() == R.id.popup_delete) {

                    remove(workout);
                    notifyDataSetChanged();

                    Toast.makeText(
                            getContext(),
                            "Exercise Deleted",
                            Toast.LENGTH_SHORT
                    ).show();

                    return true;
                }

                return false;
            });

            popup.show();
        });

        return convertView;
    }
}
