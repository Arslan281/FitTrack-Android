# FitTrack – Android Fitness Tracking App

FitTrack is an Android fitness tracking application developed using Java and XML in Android Studio. It provides users with a simple interface to explore exercises, manage workouts, and track their fitness activities.

## Features

### Core Features
- User registration and login interface.
- Forgot and reset password screens.
- Dashboard with navigation drawer and tabs.
- User profile screen.
- Exercise library with exercise information.
- Workout tracking for Push-ups, Squats, and Plank.
- Custom workout management.

### Advanced Features – Assignment 4

**1. SharedPreferences**
- Stores login session information locally.
- Maintains the user's login state when reopening the app.
- Supports logout and session clearing.

**2. SQLite Database**
- Stores workout records locally.
- Supports adding, viewing, updating, and deleting workout records.
- Allows workout history to remain available offline.

**3. REST API Integration**
- Uses Retrofit for HTTP communication.
- Retrieves posts from JSONPlaceholder using GET.
- Sends new posts using POST.
- Uses Gson for JSON conversion.

**4. WebView Integration**
- Displays external fitness resources inside the application.
- Uses Android WebView to load web content.

**5. Notifications and WorkManager**
- Sends instant local workout notifications.
- Schedules background workout reminders using WorkManager.
- Supports Android notification permission requirements.

## Technologies Used

- **Language:** Java
- **UI:** XML
- **IDE:** Android Studio
- **Local Storage:** SQLite and SharedPreferences
- **API Integration:** Retrofit and Gson
- **Background Tasks:** WorkManager
- **Notifications:** Android NotificationCompat
- **Web Content:** Android WebView
- **API Testing:** Postman

## API Information

FitTrack uses the JSONPlaceholder testing API.

Base URL: `https://jsonplaceholder.typicode.com/`

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/posts?_limit=10` | Retrieve sample posts |
| POST | `/posts` | Submit a sample post |

Note: JSONPlaceholder is a testing service. POST requests simulate data creation and do not permanently store submitted posts.

## Installation

1. Clone or download this repository.
2. Open the project in Android Studio.
3. Allow Gradle to synchronize the project dependencies.
4. Connect an Android device or start an emulator.
5. Build and run the application.

## Project Information

**Project Name:** FitTrack  
**Platform:** Android  
**Development Language:** Java  
**Project Type:** University Android Application Development Assignment

## Repository

[FitTrack – Android](https://github.com/Arslan281/FitTrack-Android)
