package com.habittracker.app.managers;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import com.habittracker.app.models.Habit;
import com.habittracker.app.utilities.HabitConstants;
import com.habittracker.app.utilities.ReminderReceiver;

import java.util.Calendar;

public class ReminderManager {
    private static final String TAG = "ReminderManager";
    private final Context context;

    public ReminderManager(Context context) {
        this.context = context.getApplicationContext();
    }

    public void scheduleHabitReminder(Habit habit) {
        if (habit == null || habit.getReminderTime() == null || habit.getReminderTime().trim().isEmpty()) {
            return;
        }
        SessionManager session = new SessionManager(context);
        if (!session.isNotificationsEnabled()) {
            return;
        }

        String[] parts = habit.getReminderTime().split(":");
        if (parts.length != 2) return;

        int hour;
        int minute;
        try {
            hour = Integer.parseInt(parts[0].trim());
            minute = Integer.parseInt(parts[1].trim());
        } catch (NumberFormatException e) {
            return;
        }

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra(HabitConstants.EXTRA_HABIT_ID, habit.getHabitId());
        intent.putExtra("habit_name", habit.getHabitName());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                (int) habit.getHabitId(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        try {
            boolean canExact = true;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                canExact = alarmManager.canScheduleExactAlarms();
            }
            if (canExact) {
                alarmManager.setRepeating(
                        AlarmManager.RTC_WAKEUP,
                        cal.getTimeInMillis(),
                        AlarmManager.INTERVAL_DAY,
                        pendingIntent
                );
            } else {
                alarmManager.setInexactRepeating(
                        AlarmManager.RTC_WAKEUP,
                        cal.getTimeInMillis(),
                        AlarmManager.INTERVAL_DAY,
                        pendingIntent
                );
            }
        } catch (SecurityException se) {
            Log.w(TAG, "Exact alarm permission missing; falling back to inexact repeating alarm", se);
            alarmManager.setInexactRepeating(
                    AlarmManager.RTC_WAKEUP,
                    cal.getTimeInMillis(),
                    AlarmManager.INTERVAL_DAY,
                    pendingIntent
            );
        }
    }

    public void cancelHabitReminder(long habitId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;
        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                (int) habitId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        alarmManager.cancel(pendingIntent);
    }
}
