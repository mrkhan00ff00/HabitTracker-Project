package com.habittracker.app.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.app.ActivityCompat;

import com.habittracker.app.R;
import com.habittracker.app.managers.BackupManager;
import com.habittracker.app.managers.ReminderManager;
import com.habittracker.app.managers.SessionManager;
import com.habittracker.app.managers.ThemeManager;
import com.habittracker.app.models.Habit;
import com.habittracker.app.repositories.HabitRepository;
import com.habittracker.app.utilities.BottomNavHelper;
import com.habittracker.app.utilities.DateUtils;
import com.habittracker.app.utilities.EdgeToEdgeHelper;
import com.habittracker.app.utilities.NotificationHelper;

import java.util.List;

public class SettingsActivity extends AppCompatActivity {

    private static final int REQ_SETTINGS_NOTIF = 2001;

    private SessionManager sessionManager;
    private HabitRepository habitRepository;
    private BackupManager backupManager;
    private TextView tvUserName, tvUserDesc, tvThemeValue;
    private SwitchCompat switchNotifications;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        sessionManager = new SessionManager(this);
        habitRepository = new HabitRepository(this);
        backupManager = new BackupManager(this);

        tvUserName = findViewById(R.id.tvSettingsUserName);
        tvUserDesc = findViewById(R.id.tvSettingsUserDesc);
        tvThemeValue = findViewById(R.id.tvThemeValue);
        switchNotifications = findViewById(R.id.switchSettingsNotifications);

        findViewById(R.id.cardProfile).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));

        findViewById(R.id.rowMyProfile).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));

        findViewById(R.id.rowDarkMode).setOnClickListener(v -> toggleDarkMode());

        switchNotifications.setChecked(sessionManager.isNotificationsEnabled());
        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked && !NotificationHelper.hasNotificationPermission(this)) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_SETTINGS_NOTIF);
                } else {
                    Toast.makeText(this, "Please enable notifications in system app settings.", Toast.LENGTH_LONG).show();
                }
            }
            sessionManager.setNotificationsEnabled(isChecked);
            habitRepository.saveSetting("notifications_enabled", String.valueOf(isChecked));
            ReminderManager rm = new ReminderManager(this);
            List<Habit> habits = habitRepository.getActiveHabitsForUserOnDate(
                    sessionManager.getUserId(), DateUtils.getTodayIso());
            for (Habit h : habits) {
                if (isChecked) rm.scheduleHabitReminder(h);
                else rm.cancelHabitReminder(h.getHabitId());
            }
            Toast.makeText(this, isChecked ? "Reminders enabled" : "Reminders paused", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.rowBackupRestore).setOnClickListener(v -> showBackupRestoreDialog());
        findViewById(R.id.rowResetProgress).setOnClickListener(v -> confirmResetProgress());
        findViewById(R.id.rowAboutApp).setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));
        findViewById(R.id.rowRateUs).setOnClickListener(v -> showRateDialog());
        findViewById(R.id.rowPrivacyPolicy).setOnClickListener(v -> showPrivacyDialog());

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        BottomNavHelper.setup(this, BottomNavHelper.TAB_SETTINGS);
        EdgeToEdgeHelper.apply(this, findViewById(R.id.headerSettings), findViewById(R.id.includeBottomNav));
    }

    @Override
    protected void onResume() {
        super.onResume();
        tvUserName.setText(sessionManager.getUserName());
        tvUserDesc.setText(sessionManager.getUserEmail().isEmpty()
                ? "Habit Tracker User" : sessionManager.getUserEmail());
        tvThemeValue.setText(sessionManager.isDarkModeEnabled() ? "Dark" : "Light");
    }

    private void toggleDarkMode() {
        boolean next = !sessionManager.isDarkModeEnabled();
        sessionManager.setDarkModeEnabled(next);
        habitRepository.saveSetting("dark_mode", String.valueOf(next));
        ThemeManager.applyTheme(next);
        tvThemeValue.setText(next ? "Dark" : "Light");
    }

    private void showBackupRestoreDialog() {
        String[] options = {"Backup Database Locally", "Restore from Local Backup"};
        new AlertDialog.Builder(this)
                .setTitle("Backup & Restore")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        boolean ok = backupManager.backupDatabase();
                        Toast.makeText(this, ok ? "Local backup saved successfully!" : "Backup failed", Toast.LENGTH_SHORT).show();
                    } else {
                        boolean ok = backupManager.restoreDatabase();
                        Toast.makeText(this, ok ? "Database restored!" : "No local backup found yet", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void confirmResetProgress() {
        new AlertDialog.Builder(this)
                .setTitle("Reset Progress")
                .setMessage("Clear all habit completion history while keeping your habits?")
                .setPositiveButton("Reset", (d, w) -> {
                    habitRepository.resetUserProgress(sessionManager.getUserId());
                    Toast.makeText(this, "Progress history cleared", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showRateDialog() {
        String[] ratings = {"★★★★★  5 Stars — Love it!", "★★★★☆  4 Stars — Great", "★★★☆☆  3 Stars — Good"};
        new AlertDialog.Builder(this)
                .setTitle("Rate Habit Tracker")
                .setItems(ratings, (d, which) ->
                        Toast.makeText(this, "Thank you for rating Habit Tracker!", Toast.LENGTH_SHORT).show())
                .setNegativeButton("Later", null)
                .show();
    }

    private void showPrivacyDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Privacy Policy")
                .setMessage("Habit Tracker stores all account credentials, habits, and completion logs locally on your device using SQLite. No personal data leaves your phone.")
                .setPositiveButton("OK", null)
                .show();
    }
}
