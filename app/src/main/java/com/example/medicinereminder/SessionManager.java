package com.example.medicinereminder;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SessionManager.java
 * Manages the JWT token stored in SharedPreferences.
 * Acts as the Android equivalent of "token storage" in a web app.
 *
 * Usage:
 * SessionManager session = new SessionManager(context);
 * session.saveToken("eyJ..."); // After login
 * session.getToken(); // Include in API headers
 * session.isLoggedIn(); // Check on app start
 * session.logout(); // Clear and redirect
 */
public class SessionManager {

    private static final String PREF_NAME = "AuthSession";
    private static final String KEY_TOKEN = "jwt_token";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    /**
     * Save the JWT token received from the backend after login/signup.
     */
    public void saveToken(String token) {
        editor.putString(KEY_TOKEN, token);
        editor.apply();
    }

    /**
     * Save user info locally so we can display it without extra API calls.
     */
    public void saveUserInfo(String name, String email) {
        editor.putString(KEY_USER_NAME, name);
        editor.putString(KEY_USER_EMAIL, email);
        editor.apply();
    }

    /**
     * Get the stored JWT token.
     * Include this in all protected API requests:
     * "Authorization: Bearer " + session.getToken()
     */
    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "User");
    }

    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, "");
    }

    /**
     * Returns true if a token is saved (user is logged in).
     * Used in SplashActivity to decide where to navigate.
     */
    public boolean isLoggedIn() {
        return getToken() != null;
    }

    /**
     * Clears all saved session data.
     * Call this on logout. The user must log in again to get a new token.
     */
    public void logout() {
        editor.clear();
        editor.apply();
    }

    // ── Intake Tracking (for Weekly Graph) ────────────────────────────────────

    public void incrementTotalCount(String date) {
        int count = prefs.getInt(date + "_total", 0);
        editor.putInt(date + "_total", count + 1);
        editor.apply();
    }

    public void incrementTakenCount(String date) {
        int count = prefs.getInt(date + "_taken", 0);
        editor.putInt(date + "_taken", count + 1);
        editor.apply();
    }

    public int getTotalCount(String date) {
        return prefs.getInt(date + "_total", 0);
    }

    public int getTakenCount(String date) {
        return prefs.getInt(date + "_taken", 0);
    }
}

