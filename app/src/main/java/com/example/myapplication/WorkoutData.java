
package com.example.myapplication;

import java.util.ArrayList;

public class WorkoutData {

    public static ArrayList<WorkoutItem> getWorkouts() {

        ArrayList<WorkoutItem> workouts = new ArrayList<>();

        workouts.add(new WorkoutItem(
                "Push-ups",
                "Strength",
                "10 reps",
                "A simple upper body exercise."
        ));

        workouts.add(new WorkoutItem(
                "Squats",
                "Strength",
                "15 reps",
                "Build strength in your legs."
        ));

        workouts.add(new WorkoutItem(
                "Plank",
                "Core",
                "30 seconds",
                "Improve core stability."
        ));

        workouts.add(new WorkoutItem(
                "Jumping Jacks",
                "Cardio",
                "1 minute",
                "A quick full-body warm-up."
        ));

        workouts.add(new WorkoutItem(
                "Walking",
                "Cardio",
                "20 minutes",
                "A simple daily activity."
        ));

        workouts.add(new WorkoutItem(
                "Lunges",
                "Strength",
                "12 reps",
                "Train your legs and balance."
        ));

        return workouts;
    }
}
