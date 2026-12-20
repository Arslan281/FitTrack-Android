
package com.example.myapplication;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class NotificationActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 101;

    private static final int ACTION_NONE = 0;
    private static final int ACTION_INSTANT = 1;
    private static final int ACTION_SCHEDULE = 2;

    private int pendingAction = ACTION_NONE;

    private Button triggerInstantButton, scheduleReminderButton;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        Toolbar toolbar = findViewById(R.id.notifToolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> finish());

        triggerInstantButton = findViewById(R.id.triggerTestNotifButton);
        scheduleReminderButton = findViewById(R.id.scheduleReminderButton);
        statusText = findViewById(R.id.notifStatusText);

        NotificationHelper.createNotificationChannel(this);

        triggerInstantButton.setOnClickListener(v ->
                performAction(ACTION_INSTANT));

        scheduleReminderButton.setOnClickListener(v ->
                performAction(ACTION_SCHEDULE));
    }

    private void performAction(int action) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                pendingAction = action;

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{
                                Manifest.permission.POST_NOTIFICATIONS
                        },
                        PERMISSION_REQUEST_CODE
                );

                return;
            }
        }

        executeAction(action);
    }

    private void executeAction(int action) {

        if (action == ACTION_INSTANT) {

            NotificationHelper.sendWorkoutNotification(
                    this,
                    "FitTrack Test Notification",
                    "Great job staying active! Keep tracking your workouts."
            );

            statusText.setText("Instant notification sent!");
            Toast.makeText(this,
                    "Notification Sent!",
                    Toast.LENGTH_SHORT).show();

        } else if (action == ACTION_SCHEDULE) {

            NotificationHelper.scheduleWorkoutReminder(this, 10);

            statusText.setText(
                    "Workout reminder scheduled for approximately 10 seconds."
            );

            Toast.makeText(this,
                    "Reminder Scheduled!",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {

            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                int action = pendingAction;
                pendingAction = ACTION_NONE;

                Toast.makeText(this,
                        "Notification permission granted!",
                        Toast.LENGTH_SHORT).show();

                executeAction(action);

            } else {

                pendingAction = ACTION_NONE;

                statusText.setText(
                        "Notification permission denied. Enable it in Settings."
                );

                Toast.makeText(this,
                        "Notification permission denied.",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }
}
