package com.habittracker.app.utilities;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.habittracker.app.managers.ReminderManager;
import com.habittracker.app.managers.SessionManager;
import com.habittracker.app.models.Habit;
import com.habittracker.app.repositories.HabitRepository;

import java.util.List;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            SessionManager session = new SessionManager(context);
            if (!session.isLoggedIn() || !session.isNotificationsEnabled()) return;

            HabitRepository repo = new HabitRepository(context);
            ReminderManager reminderManager = new ReminderManager(context);
            List<Habit> habits = repo.getActiveHabitsForUserOnDate(session.getUserId(), DateUtils.getTodayIso());
            for (Habit h : habits) {
                reminderManager.scheduleHabitReminder(h);
            }
        }
    }
}
