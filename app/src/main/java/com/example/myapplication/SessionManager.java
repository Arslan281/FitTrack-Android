package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "FitTrackPrefs";
    private static final String KEY_LOGIN = "isLoggedIn";
    private static final String KEY_EMAIL = "userEmail";

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );
    }

    public void saveSession(String email) {
        SharedPreferences.Editor editor = preferences.edit();

        editor.putBoolean(KEY_LOGIN, true);
        editor.putString(KEY_EMAIL, email);

        editor.apply();
    }

    public boolean isLoggedIn() {
        return preferences.getBoolean(KEY_LOGIN, false);
    }

    public String getEmail() {
        return preferences.getString(KEY_EMAIL, "");
    }

    public void logout() {
        preferences.edit().clear().apply();
    }
}
