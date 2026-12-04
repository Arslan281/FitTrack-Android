
# FitTrack – Android Fitness Application

## Project Overview

FitTrack is an Android fitness companion application developed using Java and XML in Android Studio. It demonstrates Android UI design, Activity navigation, data handling, adapters, and different navigation and menu components.

## Implemented Features

### Assignment 2 – Core Application
- Splash Screen with automatic navigation
- Login and Registration screens with input validation
- Forgot Password and Reset Password screens
- Dashboard with fitness modules displayed using GridLayout
- Interactive Workout Tracker with exercise selection and progress bar
- User Profile with editing and Logout options
- Light and Dark Mode support
- Landscape-specific string resources

### Assignment 3 – Advanced Android Features
- Custom ArrayAdapter for displaying workout information
- ListView-based Exercise Library
- Local ArrayList data source containing exercise information
- Options Menu in the Dashboard Toolbar
- Context Menu with View Details and Delete options
- Popup Menu for individual exercise items
- Tab Navigation for Home, Exercises, and Workout
- Navigation Drawer for accessing major application sections
- Click listeners and menu selection handling

## Data Source and Adapter

The Exercise Library uses a local ArrayList of WorkoutItem objects as its data source.

Each workout contains:
- Exercise name
- Exercise category
- Duration or repetitions
- Exercise description

A custom WorkoutAdapter extends Android's ArrayAdapter to display workout data using a custom XML row layout.

## Technologies Used

- Java
- XML
- Android Studio
- AndroidX AppCompat
- Material Components
- SharedPreferences
- Android Intents
- ArrayList and ArrayAdapter
- ListView
- TabLayout
- NavigationView
- PopupMenu and ContextMenu

## Android Concepts Demonstrated

- LinearLayout, ConstraintLayout, RelativeLayout, and GridLayout
- Custom layouts and reusable row designs
- Adapters and local data collections
- Options, Context, and Popup Menus
- Tab-based navigation
- Navigation Drawer
- Explicit Intents between Activities
- Input validation
- Default and alternative resources (`values/`, `values-night/`, and `values-land/`)

## Navigation Flow

Splash → Login → Dashboard

Dashboard → Exercise Library / Workout Tracker / Profile

Dashboard Toolbar → Options Menu

Dashboard Tabs → Home / Exercises / Workout

Navigation Drawer → Home / Exercises / Workout / Profile / Logout

Login → Register → Login

Login → Forgot Password → Reset Password → Login

Profile → Logout → Login

## How to Run

1. Clone or download this repository.
2. Open the project in Android Studio.
3. Allow Gradle synchronization to complete.
4. Connect an Android device or start an emulator.
5. Build and run the application.

## Note

Authentication and password recovery are simulated locally for academic demonstration purposes. Exercise information is stored in an in-memory ArrayList and is not connected to a remote database.

## Repository

GitHub: https://github.com/Arslan281/FitTrack-Android
