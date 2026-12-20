package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;

public class DashboardActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    ActionBarDrawerToggle drawerToggle;

    TextView workoutCard, waterCard, stepsCard, goalsCard;
    Button profileButton, logoutButton, exerciseLibraryButton;

    SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        sessionManager = new SessionManager(this);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.dashboardToolbar);
        setSupportActionBar(toolbar);

        // Navigation Drawer
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);

        if (drawerLayout != null && navigationView != null) {

            drawerToggle = new ActionBarDrawerToggle(
                    this,
                    drawerLayout,
                    toolbar,
                    R.string.navigation_drawer_open,
                    R.string.navigation_drawer_close
            );

            drawerLayout.addDrawerListener(drawerToggle);
            drawerToggle.syncState();

            navigationView.setNavigationItemSelectedListener(item -> {

                int id = item.getItemId();

                drawerLayout.closeDrawer(GravityCompat.START);

                if (id == R.id.drawer_home) {
                    // Remain on Dashboard

                } else if (id == R.id.drawer_exercises) {
                    startActivity(new Intent(this,
                            ExerciseLibraryActivity.class));

                } else if (id == R.id.drawer_workout) {
                    startActivity(new Intent(this,
                            WorkoutActivity.class));

                } else if (id == R.id.drawer_profile) {
                    startActivity(new Intent(this,
                            ProfileActivity.class));

                } else if (id == R.id.drawer_logout) {
                    logout();
                }

                return true;
            });
        }

        // Dashboard Tabs
        TabLayout dashboardTabs = findViewById(R.id.dashboardTabs);

        if (dashboardTabs != null) {
            dashboardTabs.addOnTabSelectedListener(
                    new TabLayout.OnTabSelectedListener() {

                        @Override
                        public void onTabSelected(TabLayout.Tab tab) {

                            if (tab.getPosition() == 0) {
                                // Home

                            } else if (tab.getPosition() == 1) {
                                startActivity(new Intent(
                                        DashboardActivity.this,
                                        ExerciseLibraryActivity.class
                                ));

                            } else if (tab.getPosition() == 2) {
                                startActivity(new Intent(
                                        DashboardActivity.this,
                                        WorkoutActivity.class
                                ));
                            }
                        }

                        @Override
                        public void onTabUnselected(TabLayout.Tab tab) {
                        }

                        @Override
                        public void onTabReselected(TabLayout.Tab tab) {
                        }
                    });
        }

        // Dashboard Views
        workoutCard = findViewById(R.id.workoutCard);
        exerciseLibraryButton = findViewById(R.id.exerciseLibraryButton);
        waterCard = findViewById(R.id.waterCard);
        stepsCard = findViewById(R.id.stepsCard);
        goalsCard = findViewById(R.id.goalsCard);

        profileButton = findViewById(R.id.profileButton);
        logoutButton = findViewById(R.id.logoutButton);

        // Workout Tracker
        if (workoutCard != null) {
            workoutCard.setOnClickListener(v ->
                    startActivity(new Intent(this,
                            WorkoutActivity.class)));
        }

        // Exercise Library
        if (exerciseLibraryButton != null) {
            exerciseLibraryButton.setOnClickListener(v ->
                    startActivity(new Intent(this,
                            ExerciseLibraryActivity.class)));
        }

        // Water Goal
        if (waterCard != null) {
            waterCard.setOnClickListener(v ->
                    Toast.makeText(this,
                            "Daily water goal: 8 glasses",
                            Toast.LENGTH_SHORT).show());
        }

        // Steps
        if (stepsCard != null) {
            stepsCard.setOnClickListener(v ->
                    Toast.makeText(this,
                            "Daily steps: 5,000",
                            Toast.LENGTH_SHORT).show());
        }

        // Goals
        if (goalsCard != null) {
            goalsCard.setOnClickListener(v ->
                    Toast.makeText(this,
                            "Stay active and healthy!",
                            Toast.LENGTH_SHORT).show());
        }

        // Profile
        if (profileButton != null) {
            profileButton.setOnClickListener(v ->
                    startActivity(new Intent(this,
                            ProfileActivity.class)));
        }

        // Logout Button
        if (logoutButton != null) {
            logoutButton.setOnClickListener(v -> logout());
        }
    }

    // Options Menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.dashboard_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (drawerToggle != null &&
                drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }

        int id = item.getItemId();

        if (id == R.id.menu_exercises) {
            startActivity(new Intent(this,
                    ExerciseLibraryActivity.class));
            return true;

        } else if (id == R.id.menu_workout) {
            startActivity(new Intent(this,
                    WorkoutActivity.class));
            return true;

        } else if (id == R.id.menu_profile) {
            startActivity(new Intent(this,
                    ProfileActivity.class));
            return true;

        } else if (id == R.id.menu_logout) {
            logout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // Shared logout method
    private void logout() {

        sessionManager.logout();

        Intent intent = new Intent(
                DashboardActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}