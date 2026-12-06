package com.habittracker.app.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.habittracker.app.R;
import com.habittracker.app.database.HabitDatabaseHelper;
import com.habittracker.app.models.Habit;
import com.habittracker.app.models.HabitHistoryItem;
import com.habittracker.app.models.HabitStatItem;
import com.habittracker.app.utilities.DateUtils;
import com.habittracker.app.utilities.HabitConstants;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HabitRepository {
    private final HabitDatabaseHelper dbHelper;
    private final Context context;

    public HabitRepository(Context context) {
        this.context = context.getApplicationContext();
        this.dbHelper = HabitDatabaseHelper.getInstance(this.context);
    }

    public long insertHabit(Habit habit) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(HabitDatabaseHelper.COL_HABIT_USER_ID, habit.getUserId());
        cv.put(HabitDatabaseHelper.COL_HABIT_NAME, habit.getHabitName().trim());
        cv.put(HabitDatabaseHelper.COL_DESCRIPTION, habit.getDescription() == null ? "" : habit.getDescription().trim());
        cv.put(HabitDatabaseHelper.COL_CATEGORY, habit.getCategory());
        cv.put(HabitDatabaseHelper.COL_ICON, habit.getIcon());
        cv.put(HabitDatabaseHelper.COL_DAILY_GOAL, habit.getDailyGoal());
        cv.put(HabitDatabaseHelper.COL_REMINDER_TIME, habit.getReminderTime());
        cv.put(HabitDatabaseHelper.COL_CREATED_DATE, habit.getCreatedDate() != null ? habit.getCreatedDate() : DateUtils.getTodayIso());
        cv.put(HabitDatabaseHelper.COL_IS_ACTIVE, habit.isActive() ? 1 : 0);
        return db.insert(HabitDatabaseHelper.TABLE_HABITS, null, cv);
    }

    public boolean updateHabit(Habit habit) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(HabitDatabaseHelper.COL_HABIT_NAME, habit.getHabitName().trim());
        cv.put(HabitDatabaseHelper.COL_DESCRIPTION, habit.getDescription() == null ? "" : habit.getDescription().trim());
        cv.put(HabitDatabaseHelper.COL_CATEGORY, habit.getCategory());
        cv.put(HabitDatabaseHelper.COL_ICON, habit.getIcon());
        cv.put(HabitDatabaseHelper.COL_DAILY_GOAL, habit.getDailyGoal());
        cv.put(HabitDatabaseHelper.COL_REMINDER_TIME, habit.getReminderTime());
        cv.put(HabitDatabaseHelper.COL_IS_ACTIVE, habit.isActive() ? 1 : 0);
        int rows = db.update(HabitDatabaseHelper.TABLE_HABITS, cv,
                HabitDatabaseHelper.COL_HABIT_ID + "=?", new String[]{String.valueOf(habit.getHabitId())});
        return rows > 0;
    }

    public boolean deleteHabit(long habitId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(HabitDatabaseHelper.TABLE_HABITS,
                HabitDatabaseHelper.COL_HABIT_ID + "=?", new String[]{String.valueOf(habitId)});
        return rows > 0;
    }

    public Habit getHabitById(long habitId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String today = DateUtils.getTodayIso();
        try (Cursor c = db.rawQuery(
                "SELECT * FROM " + HabitDatabaseHelper.TABLE_HABITS + " WHERE " + HabitDatabaseHelper.COL_HABIT_ID + "=?",
                new String[]{String.valueOf(habitId)})) {
            if (c.moveToFirst()) {
                Habit h = mapCursorToHabit(c);
                h.setCompletedToday(isHabitCompletedOnDate(h.getHabitId(), today));
                return h;
            }
        }
        return null;
    }

    public List<Habit> getActiveHabitsForUserOnDate(long userId, String isoDate) {
        List<Habit> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT * FROM " + HabitDatabaseHelper.TABLE_HABITS
                        + " WHERE " + HabitDatabaseHelper.COL_HABIT_USER_ID + "=? AND " + HabitDatabaseHelper.COL_IS_ACTIVE + "=1"
                        + " ORDER BY " + HabitDatabaseHelper.COL_HABIT_ID + " ASC",
                new String[]{String.valueOf(userId)})) {
            while (c.moveToNext()) {
                Habit h = mapCursorToHabit(c);
                h.setCompletedToday(isHabitCompletedOnDate(h.getHabitId(), isoDate));
                list.add(h);
            }
        }
        return list;
    }

    public boolean isHabitCompletedOnDate(long habitId, String isoDate) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT " + HabitDatabaseHelper.COL_COMPLETION_ID + " FROM " + HabitDatabaseHelper.TABLE_COMPLETIONS
                        + " WHERE " + HabitDatabaseHelper.COL_COMP_HABIT_ID + "=? AND " + HabitDatabaseHelper.COL_COMPLETION_DATE + "=? AND " + HabitDatabaseHelper.COL_COMPLETION_STATUS + "=?",
                new String[]{String.valueOf(habitId), isoDate, HabitConstants.STATUS_COMPLETED})) {
            return c.moveToFirst();
        }
    }

    /**
     * Inserts completion safely without duplicating same-date records (UNIQUE constraint enforced).
     */
    public boolean markHabitCompleted(long habitId, String isoDate) {
        if (isHabitCompletedOnDate(habitId, isoDate)) {
            return false; // Prevent duplicate completion on same date
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(HabitDatabaseHelper.COL_COMP_HABIT_ID, habitId);
        cv.put(HabitDatabaseHelper.COL_COMPLETION_DATE, isoDate);
        cv.put(HabitDatabaseHelper.COL_COMPLETION_STATUS, HabitConstants.STATUS_COMPLETED);
        long id = db.insertWithOnConflict(HabitDatabaseHelper.TABLE_COMPLETIONS, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
        return id != -1;
    }

    public boolean unmarkHabitCompleted(long habitId, String isoDate) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(HabitDatabaseHelper.TABLE_COMPLETIONS,
                HabitDatabaseHelper.COL_COMP_HABIT_ID + "=? AND " + HabitDatabaseHelper.COL_COMPLETION_DATE + "=?",
                new String[]{String.valueOf(habitId), isoDate});
        return rows > 0;
    }

    public boolean toggleHabitCompletion(long habitId, String isoDate) {
        if (isHabitCompletedOnDate(habitId, isoDate)) {
            unmarkHabitCompleted(habitId, isoDate);
            return false;
        } else {
            markHabitCompleted(habitId, isoDate);
            return true;
        }
    }

    public Set<String> getCompletedDatesInMonth(long userId, String yearMonthPrefix) {
        Set<String> dates = new HashSet<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT DISTINCT hc." + HabitDatabaseHelper.COL_COMPLETION_DATE
                        + " FROM " + HabitDatabaseHelper.TABLE_COMPLETIONS + " hc"
                        + " INNER JOIN " + HabitDatabaseHelper.TABLE_HABITS + " h ON hc." + HabitDatabaseHelper.COL_COMP_HABIT_ID + " = h." + HabitDatabaseHelper.COL_HABIT_ID
                        + " WHERE h." + HabitDatabaseHelper.COL_HABIT_USER_ID + "=? AND hc." + HabitDatabaseHelper.COL_COMPLETION_STATUS + "=? AND hc." + HabitDatabaseHelper.COL_COMPLETION_DATE + " LIKE ?",
                new String[]{String.valueOf(userId), HabitConstants.STATUS_COMPLETED, yearMonthPrefix + "%"})) {
            while (c.moveToNext()) {
                dates.add(c.getString(0));
            }
        }
        return dates;
    }

    public int getCompletedCountForHabit(long habitId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT COUNT(*) FROM " + HabitDatabaseHelper.TABLE_COMPLETIONS
                        + " WHERE " + HabitDatabaseHelper.COL_COMP_HABIT_ID + "=? AND " + HabitDatabaseHelper.COL_COMPLETION_STATUS + "=?",
                new String[]{String.valueOf(habitId), HabitConstants.STATUS_COMPLETED})) {
            if (c.moveToFirst()) return c.getInt(0);
        }
        return 0;
    }

    public int getCurrentStreakForHabit(long habitId) {
        int streak = 0;
        for (int i = 0; i < 365; i++) {
            String date = DateUtils.getDaysAgoIso(i);
            if (isHabitCompletedOnDate(habitId, date)) {
                streak++;
            } else if (i == 0) {
                // Allow streak to continue if today isn't completed yet
                continue;
            } else {
                break;
            }
        }
        return streak;
    }

    public int getBestStreakForHabit(long habitId) {
        int best = 0;
        int current = 0;
        for (int i = 90; i >= 0; i--) {
            if (isHabitCompletedOnDate(habitId, DateUtils.getDaysAgoIso(i))) {
                current++;
                if (current > best) best = current;
            } else {
                current = 0;
            }
        }
        return best;
    }

    public int getOverallCurrentStreak(long userId) {
        List<Habit> habits = getActiveHabitsForUserOnDate(userId, DateUtils.getTodayIso());
        if (habits.isEmpty()) return 0;
        int streak = 0;
        for (int i = 0; i < 365; i++) {
            String date = DateUtils.getDaysAgoIso(i);
            boolean anyDone = false;
            for (Habit h : habits) {
                if (isHabitCompletedOnDate(h.getHabitId(), date)) {
                    anyDone = true;
                    break;
                }
            }
            if (anyDone) {
                streak++;
            } else if (i == 0) {
                continue;
            } else {
                break;
            }
        }
        return streak;
    }

    public int getTotalActiveCompletionDays(long userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT COUNT(DISTINCT hc." + HabitDatabaseHelper.COL_COMPLETION_DATE + ")"
                        + " FROM " + HabitDatabaseHelper.TABLE_COMPLETIONS + " hc"
                        + " INNER JOIN " + HabitDatabaseHelper.TABLE_HABITS + " h ON hc." + HabitDatabaseHelper.COL_COMP_HABIT_ID + " = h." + HabitDatabaseHelper.COL_HABIT_ID
                        + " WHERE h." + HabitDatabaseHelper.COL_HABIT_USER_ID + "=? AND hc." + HabitDatabaseHelper.COL_COMPLETION_STATUS + "=?",
                new String[]{String.valueOf(userId), HabitConstants.STATUS_COMPLETED})) {
            if (c.moveToFirst()) return c.getInt(0);
        }
        return 0;
    }

    public int[] getPeriodStats(long userId, int daysWindow) {
        List<Habit> habits = getActiveHabitsForUserOnDate(userId, DateUtils.getTodayIso());
        if (habits.isEmpty()) return new int[]{0, 0, 0, 0};

        int doneCount = 0;
        int totalExpected = habits.size() * daysWindow;
        for (int i = 0; i < daysWindow; i++) {
            String d = DateUtils.getDaysAgoIso(i);
            for (Habit h : habits) {
                if (isHabitCompletedOnDate(h.getHabitId(), d)) {
                    doneCount++;
                }
            }
        }
        int missedCount = Math.max(0, totalExpected - doneCount);
        int percent = totalExpected > 0 ? Math.round((doneCount * 100f) / totalExpected) : 0;
        return new int[]{doneCount, missedCount, totalExpected, percent};
    }

    public List<HabitStatItem> getHabitBreakdownStats(long userId, int daysWindow) {
        List<HabitStatItem> stats = new ArrayList<>();
        List<Habit> habits = getActiveHabitsForUserOnDate(userId, DateUtils.getTodayIso());
        int[] palette = {
                context.getColor(R.color.mint_progress),
                context.getColor(R.color.coral_bar),
                context.getColor(R.color.peach_bar),
                context.getColor(R.color.blue_electric)
        };
        for (int idx = 0; idx < habits.size(); idx++) {
            Habit h = habits.get(idx);
            int done = 0;
            for (int d = 0; d < daysWindow; d++) {
                if (isHabitCompletedOnDate(h.getHabitId(), DateUtils.getDaysAgoIso(d))) {
                    done++;
                }
            }
            int pct = daysWindow > 0 ? Math.round((done * 100f) / daysWindow) : 0;
            stats.add(new HabitStatItem(h.getHabitId(), h.getHabitName(), h.getIcon(), pct, palette[idx % palette.length]));
        }
        return stats;
    }

    public List<HabitHistoryItem> getHabitHistory(long habitId, int daysBack) {
        List<HabitHistoryItem> items = new ArrayList<>();
        for (int i = 0; i < daysBack; i++) {
            String iso = DateUtils.getDaysAgoIso(i);
            boolean done = isHabitCompletedOnDate(habitId, iso);
            items.add(new HabitHistoryItem(DateUtils.formatDisplay(iso), done));
        }
        return items;
    }

    public void resetUserProgress(long userId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL(
                "DELETE FROM " + HabitDatabaseHelper.TABLE_COMPLETIONS
                        + " WHERE " + HabitDatabaseHelper.COL_COMP_HABIT_ID + " IN ("
                        + "SELECT " + HabitDatabaseHelper.COL_HABIT_ID + " FROM " + HabitDatabaseHelper.TABLE_HABITS
                        + " WHERE " + HabitDatabaseHelper.COL_HABIT_USER_ID + "=?)",
                new Object[]{userId}
        );
    }

    public String getSetting(String name, String defaultValue) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT " + HabitDatabaseHelper.COL_SETTING_VALUE + " FROM " + HabitDatabaseHelper.TABLE_SETTINGS
                        + " WHERE " + HabitDatabaseHelper.COL_SETTING_NAME + "=?",
                new String[]{name})) {
            if (c.moveToFirst()) return c.getString(0);
        }
        return defaultValue;
    }

    public void saveSetting(String name, String value) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(HabitDatabaseHelper.COL_SETTING_NAME, name);
        cv.put(HabitDatabaseHelper.COL_SETTING_VALUE, value);
        db.insertWithOnConflict(HabitDatabaseHelper.TABLE_SETTINGS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    private Habit mapCursorToHabit(Cursor c) {
        Habit h = new Habit();
        h.setHabitId(c.getLong(c.getColumnIndexOrThrow(HabitDatabaseHelper.COL_HABIT_ID)));
        h.setUserId(c.getLong(c.getColumnIndexOrThrow(HabitDatabaseHelper.COL_HABIT_USER_ID)));
        h.setHabitName(c.getString(c.getColumnIndexOrThrow(HabitDatabaseHelper.COL_HABIT_NAME)));
        h.setDescription(c.getString(c.getColumnIndexOrThrow(HabitDatabaseHelper.COL_DESCRIPTION)));
        h.setCategory(c.getString(c.getColumnIndexOrThrow(HabitDatabaseHelper.COL_CATEGORY)));
        h.setIcon(c.getString(c.getColumnIndexOrThrow(HabitDatabaseHelper.COL_ICON)));
        h.setDailyGoal(c.getString(c.getColumnIndexOrThrow(HabitDatabaseHelper.COL_DAILY_GOAL)));
        h.setReminderTime(c.getString(c.getColumnIndexOrThrow(HabitDatabaseHelper.COL_REMINDER_TIME)));
        h.setCreatedDate(c.getString(c.getColumnIndexOrThrow(HabitDatabaseHelper.COL_CREATED_DATE)));
        h.setActive(c.getInt(c.getColumnIndexOrThrow(HabitDatabaseHelper.COL_IS_ACTIVE)) == 1);
        return h;
    }
}
