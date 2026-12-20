
package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {

            SessionManager sessionManager = new SessionManager(this);

            Intent intent;

            if (sessionManager.isLoggedIn()) {
                intent = new Intent(MainActivity.this,
                        DashboardActivity.class);
            } else {
                intent = new Intent(MainActivity.this,
                        LoginActivity.class);
            }

            startActivity(intent);
            finish();

        }, 2000);
    }
}
