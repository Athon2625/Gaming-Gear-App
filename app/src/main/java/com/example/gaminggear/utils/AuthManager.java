package com.example.gaminggear.utils;

import android.content.Context;
import android.util.Log;

public class AuthManager {
    private static final String TAG = "AuthManager";
    private static final String PREF_SESSION_TYPE = "session_type";
    
    public enum SessionType {
        NONE, USER, ADMIN
    }
    
    public static SessionType getCurrentSessionType(Context context) {
        SharedPrefsManager prefs = SharedPrefsManager.getInstance(context);
        String sessionType = prefs.getString(PREF_SESSION_TYPE, "NONE");
        
        switch (sessionType) {
            case "USER":
                return SessionType.USER;
            case "ADMIN":
                return SessionType.ADMIN;
            default:
                return SessionType.NONE;
        }
    }
    
    public static void loginUser(Context context, String userId, String email, String name) {
        SharedPrefsManager prefs = SharedPrefsManager.getInstance(context);
        prefs.saveUserId(userId);
        prefs.saveUserEmail(email);
        prefs.saveUserName(name);
        prefs.saveString(PREF_SESSION_TYPE, "USER");
        prefs.saveBoolean("is_logged_in", true);
        
        Log.d(TAG, "✅ User logged in successfully:");
        Log.d(TAG, "  - UserID: " + userId);
        Log.d(TAG, "  - Email: " + email);
        Log.d(TAG, "  - Name: " + name);
        Log.d(TAG, "  - Session Type: USER");
        
        // Verify it was saved
        String savedSessionType = prefs.getString(PREF_SESSION_TYPE, "NONE");
        Log.d(TAG, "  - Verified Session Type: " + savedSessionType);
    }
    
    public static void loginAdmin(Context context, String adminId, String email) {
        SharedPrefsManager prefs = SharedPrefsManager.getInstance(context);
        prefs.saveUserId(adminId);
        prefs.saveUserEmail(email);
        prefs.saveUserName("Admin");
        prefs.saveString(PREF_SESSION_TYPE, "ADMIN");
        prefs.saveBoolean("is_logged_in", true);
        
        Log.d(TAG, "Admin logged in: " + email);
    }
    
    public static void logout(Context context) {
        SessionType currentSession = getCurrentSessionType(context);
        SharedPrefsManager.getInstance(context).clearAll();
        
        Log.d(TAG, "Logged out from " + currentSession);
    }
    
    public static boolean isUserSession(Context context) {
        return getCurrentSessionType(context) == SessionType.USER;
    }
    
    public static boolean isAdminSession(Context context) {
        return getCurrentSessionType(context) == SessionType.ADMIN;
    }
    
    public static boolean isLoggedIn(Context context) {
        return getCurrentSessionType(context) != SessionType.NONE;
    }
    
    public static String getAdminEmail(Context context) {
        if (isAdminSession(context)) {
            return SharedPrefsManager.getInstance(context).getUserEmail();
        }
        return "admin@gmail.com";
    }
}
