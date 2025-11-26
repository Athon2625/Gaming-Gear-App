package com.example.gaminggear.utils;

/**
 * Central configuration for the app
 * Set USE_FIREBASE to false to use Mock Data (for testing without Firebase)
 * Set USE_FIREBASE to true to use real Firebase backend
 */
public class AppConfig {
    
    /**
     * Main toggle between Firebase and Mock Data
     * 
     * FALSE = Mock Data Mode (uses MockDataSource, no Firebase needed)
     * TRUE = Firebase Mode (requires google-services.json and Firebase setup)
     * 
     * Note: Individual repositories have their own USE_MOCK_DATA flags
     * Change this constant to affect all repositories at once (TODO: implement)
     */
    public static final boolean USE_FIREBASE = true;
    
    /**
     * Enable debug logging
     */
    public static final boolean DEBUG = true;
    
    /**
     * Auto-login for testing (bypass login screen)
     * WARNING: Only use in development
     */
    public static final boolean AUTO_LOGIN_FOR_TESTING = false;
    public static final String TEST_EMAIL = "test@example.com";
    public static final String TEST_PASSWORD = "123456";
    
    /**
     * Enable data seeding button in SetupActivity
     */
    public static final boolean ENABLE_DATA_SEEDING = true;
    
    /**
     * Network timeout in seconds
     */
    public static final int NETWORK_TIMEOUT_SECONDS = 30;
    
    /**
     * Image loading configuration
     */
    public static final boolean ENABLE_IMAGE_CACHING = true;
    public static final boolean LOAD_THUMBNAIL_FIRST = true;
    
    /**
     * Get current mode as string
     */
    public static String getMode() {
        return USE_FIREBASE ? "Firebase Mode" : "Mock Data Mode";
    }
    
    /**
     * Get mode emoji
     */
    public static String getModeEmoji() {
        return USE_FIREBASE ? "🔥" : "🧪";
    }
}
