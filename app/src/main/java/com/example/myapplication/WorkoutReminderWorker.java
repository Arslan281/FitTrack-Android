package com.example.myapplication;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class WorkoutReminderWorker extends Worker {

    public WorkoutReminderWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        NotificationHelper.sendWorkoutNotification(
                getApplicationContext(),
                "Scheduled Workout Reminder! 🏋",
                "It's time for your daily workout! Stay active and keep pushing!"
        );
        return Result.success();
    }
}
