package com.habittracker.app.utilities;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.habittracker.app.managers.SessionManager;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        SessionManager session = new SessionManager(context);
        if (!session.isNotificationsEnabled()) return;

        long habitId = intent.getLongExtra(HabitConstants.EXTRA_HABIT_ID, 100);
        String habitName = intent.getStringExtra("habit_name");
        if (habitName == null || habitName.isEmpty()) {
            habitName = "Habit Reminder";
        }
        NotificationHelper.showHabitNotification(
                context,
                (int) habitId,
                "Time for: " + habitName,
                "Keep your daily streak alive! Tap to mark it completed."
        );
    }
}
