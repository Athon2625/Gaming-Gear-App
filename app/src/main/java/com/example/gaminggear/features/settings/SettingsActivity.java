package com.example.gaminggear.features.settings;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.gaminggear.R;
import com.example.gaminggear.databinding.ActivitySettingsBinding;

public class SettingsActivity extends AppCompatActivity {

    private ActivitySettingsBinding binding;
    private SharedPreferences prefs;
    private static final String PREFS_NAME = "app_settings";
    private static final String KEY_NOTIFICATIONS = "push_notifications";
    private static final String KEY_EMAIL_NOTIF = "email_notifications";
    private static final String KEY_LANGUAGE = "language";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        
        setupViews();
        loadSettings();
    }

    private void setupViews() {
        // Back button
        binding.btnBack.setOnClickListener(v -> finish());

        // Account Section
        binding.cardEditProfile.setOnClickListener(v -> {
            Toast.makeText(this, "Edit Profile feature coming soon!", Toast.LENGTH_SHORT).show();
        });

        binding.cardChangePassword.setOnClickListener(v -> {
            Toast.makeText(this, "Change Password feature coming soon!", Toast.LENGTH_SHORT).show();
        });

        // App Settings
        binding.switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_NOTIFICATIONS, isChecked).apply();
            Toast.makeText(this, "Push notifications " + (isChecked ? "enabled" : "disabled"), 
                Toast.LENGTH_SHORT).show();
        });

        binding.switchEmailNotif.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_EMAIL_NOTIF, isChecked).apply();
            Toast.makeText(this, "Email notifications " + (isChecked ? "enabled" : "disabled"), 
                Toast.LENGTH_SHORT).show();
        });

        binding.cardLanguage.setOnClickListener(v -> showLanguageDialog());

        // Other Section
        binding.cardAbout.setOnClickListener(v -> showAboutDialog());
        
        binding.cardPrivacy.setOnClickListener(v -> {
            Toast.makeText(this, "Privacy Policy feature coming soon!", Toast.LENGTH_SHORT).show();
        });

        binding.cardTerms.setOnClickListener(v -> {
            Toast.makeText(this, "Terms & Conditions feature coming soon!", Toast.LENGTH_SHORT).show();
        });

        binding.cardHelp.setOnClickListener(v -> {
            Toast.makeText(this, "Help & Support feature coming soon!", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadSettings() {
        // Load saved settings
        boolean notificationsEnabled = prefs.getBoolean(KEY_NOTIFICATIONS, true);
        boolean emailNotifEnabled = prefs.getBoolean(KEY_EMAIL_NOTIF, true);
        String language = prefs.getString(KEY_LANGUAGE, "English");

        binding.switchNotifications.setChecked(notificationsEnabled);
        binding.switchEmailNotif.setChecked(emailNotifEnabled);
        binding.tvCurrentLanguage.setText(language);
    }

    private void showLanguageDialog() {
        String[] languages = {"English", "Tiếng Việt", "中文", "日本語", "한국어"};
        String currentLanguage = prefs.getString(KEY_LANGUAGE, "English");
        int checkedItem = 0;

        // Find current language index
        for (int i = 0; i < languages.length; i++) {
            if (languages[i].equals(currentLanguage)) {
                checkedItem = i;
                break;
            }
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Language");
        builder.setSingleChoiceItems(languages, checkedItem, (dialog, which) -> {
            String selectedLanguage = languages[which];
            prefs.edit().putString(KEY_LANGUAGE, selectedLanguage).apply();
            binding.tvCurrentLanguage.setText(selectedLanguage);
            Toast.makeText(this, "Language changed to " + selectedLanguage, Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showAboutDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("About Gaming Gear");
        builder.setMessage(
            "Gaming Gear v1.0.0\n\n" +
            "Your ultimate destination for gaming equipment and accessories.\n\n" +
            "Features:\n" +
            "• Browse gaming products\n" +
            "• Manage favorites\n" +
            "• Track orders\n" +
            "• Secure checkout\n" +
            "• Multiple payment options\n\n" +
            "© 2025 Gaming Gear. All rights reserved."
        );
        builder.setPositiveButton("OK", null);
        builder.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
