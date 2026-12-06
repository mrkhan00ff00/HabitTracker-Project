package com.habittracker.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.habittracker.app.utilities.DateUtils;
import com.habittracker.app.utilities.HabitConstants;
import com.habittracker.app.utilities.PasswordUtils;

public class HabitDatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "habit_tracker.db";
    public static final int DATABASE_VERSION = 1;

    // USERS table
    public static final String TABLE_USERS = "USERS";
    public static final String COL_USER_ID = "user_id";
    public static final String COL_NAME = "name";
    public static final String COL_EMAIL = "email";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD_HASH = "password_hash";

    // HABITS table
    public static final String TABLE_HABITS = "HABITS";
    public static final String COL_HABIT_ID = "habit_id";
    public static final String COL_HABIT_USER_ID = "user_id";
    public static final String COL_HABIT_NAME = "habit_name";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_CATEGORY = "category";
    public static final String COL_ICON = "icon";
    public static final String COL_DAILY_GOAL = "daily_goal";
    public static final String COL_REMINDER_TIME = "reminder_time";
    public static final String COL_CREATED_DATE = "created_date";
    public static final String COL_IS_ACTIVE = "is_active";

    // HABIT_COMPLETIONS table
    public static final String TABLE_COMPLETIONS = "HABIT_COMPLETIONS";
    public static final String COL_COMPLETION_ID = "completion_id";
    public static final String COL_COMP_HABIT_ID = "habit_id";
    public static final String COL_COMPLETION_DATE = "completion_date";
    public static final String COL_COMPLETION_STATUS = "completion_status";

    // SETTINGS table
    public static final String TABLE_SETTINGS = "SETTINGS";
    public static final String COL_SETTING_ID = "setting_id";
    public static final String COL_SETTING_NAME = "setting_name";
    public static final String COL_SETTING_VALUE = "setting_value";

    private static HabitDatabaseHelper instance;

    public static synchronized HabitDatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new HabitDatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private HabitDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsers = "CREATE TABLE " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_EMAIL + " TEXT NOT NULL UNIQUE, "
                + COL_USERNAME + " TEXT NOT NULL UNIQUE, "
                + COL_PASSWORD_HASH + " TEXT NOT NULL"
                + ")";

        String createHabits = "CREATE TABLE " + TABLE_HABITS + " ("
                + COL_HABIT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_HABIT_USER_ID + " INTEGER NOT NULL, "
                + COL_HABIT_NAME + " TEXT NOT NULL, "
                + COL_DESCRIPTION + " TEXT, "
                + COL_CATEGORY + " TEXT NOT NULL, "
                + COL_ICON + " TEXT NOT NULL, "
                + COL_DAILY_GOAL + " TEXT NOT NULL, "
                + COL_REMINDER_TIME + " TEXT, "
                + COL_CREATED_DATE + " TEXT NOT NULL, "
                + COL_IS_ACTIVE + " INTEGER NOT NULL DEFAULT 1, "
                + "FOREIGN KEY(" + COL_HABIT_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + ") ON DELETE CASCADE"
                + ")";

        String createCompletions = "CREATE TABLE " + TABLE_COMPLETIONS + " ("
                + COL_COMPLETION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_COMP_HABIT_ID + " INTEGER NOT NULL, "
                + COL_COMPLETION_DATE + " TEXT NOT NULL, "
                + COL_COMPLETION_STATUS + " TEXT NOT NULL, "
                + "UNIQUE(" + COL_COMP_HABIT_ID + ", " + COL_COMPLETION_DATE + "), "
                + "FOREIGN KEY(" + COL_COMP_HABIT_ID + ") REFERENCES " + TABLE_HABITS + "(" + COL_HABIT_ID + ") ON DELETE CASCADE"
                + ")";

        String createSettings = "CREATE TABLE " + TABLE_SETTINGS + " ("
                + COL_SETTING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_SETTING_NAME + " TEXT NOT NULL UNIQUE, "
                + COL_SETTING_VALUE + " TEXT NOT NULL"
                + ")";

        db.execSQL(createUsers);
        db.execSQL(createHabits);
        db.execSQL(createCompletions);
        db.execSQL(createSettings);

        seedInitialDemoUserAndHabits(db);
        seedDefaultSettings(db);
    }

    private void seedDefaultSettings(SQLiteDatabase db) {
        insertSetting(db, "dark_mode", "true");
        insertSetting(db, "notifications_enabled", "true");
    }

    private void insertSetting(SQLiteDatabase db, String name, String value) {
        ContentValues cv = new ContentValues();
        cv.put(COL_SETTING_NAME, name);
        cv.put(COL_SETTING_VALUE, value);
        db.insertWithOnConflict(TABLE_SETTINGS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    private void seedInitialDemoUserAndHabits(SQLiteDatabase db) {
        ContentValues userCv = new ContentValues();
        userCv.put(COL_NAME, "Rohail Khan");
        userCv.put(COL_EMAIL, "demo@habittracker.app");
        userCv.put(COL_USERNAME, "demo");
        userCv.put(COL_PASSWORD_HASH, PasswordUtils.hashPassword("demo123"));
        long demoUserId = db.insert(TABLE_USERS, null, userCv);

        if (demoUserId <= 0) return;

        String created = DateUtils.getDaysAgoIso(14);
        long h1 = insertHabitRow(db, demoUserId, "Drink Water", "8 / 8 glasses", "Health", HabitConstants.ICON_WATER, "Daily", "09:00", created);
        long h2 = insertHabitRow(db, demoUserId, "Read a Book", "30 / 30 min", "Study", HabitConstants.ICON_BOOK, "Daily", "20:00", created);
        long h3 = insertHabitRow(db, demoUserId, "Exercise", "3 times per week", "Health", HabitConstants.ICON_DUMBBELL, "3 times per week", "07:30", created);
        long h4 = insertHabitRow(db, demoUserId, "Early Sleep", "10:30 PM target", "Mindset", HabitConstants.ICON_MOON, "Daily", "22:00", created);

        String today = DateUtils.getTodayIso();
        insertCompletionRow(db, h1, today, HabitConstants.STATUS_COMPLETED);
        insertCompletionRow(db, h2, today, HabitConstants.STATUS_COMPLETED);
        insertCompletionRow(db, h3, today, HabitConstants.STATUS_COMPLETED);

        for (int d = 1; d <= 10; d++) {
            String pastDate = DateUtils.getDaysAgoIso(d);
            insertCompletionRow(db, h1, pastDate, HabitConstants.STATUS_COMPLETED);
            if (d % 2 == 0) insertCompletionRow(db, h2, pastDate, HabitConstants.STATUS_COMPLETED);
            if (d != 3) insertCompletionRow(db, h3, pastDate, HabitConstants.STATUS_COMPLETED);
            if (d % 3 != 0) insertCompletionRow(db, h4, pastDate, HabitConstants.STATUS_COMPLETED);
        }
    }

    private long insertHabitRow(SQLiteDatabase db, long userId, String name, String desc,
                                String category, String icon, String goal, String reminder, String created) {
        ContentValues cv = new ContentValues();
        cv.put(COL_HABIT_USER_ID, userId);
        cv.put(COL_HABIT_NAME, name);
        cv.put(COL_DESCRIPTION, desc);
        cv.put(COL_CATEGORY, category);
        cv.put(COL_ICON, icon);
        cv.put(COL_DAILY_GOAL, goal);
        cv.put(COL_REMINDER_TIME, reminder);
        cv.put(COL_CREATED_DATE, created);
        cv.put(COL_IS_ACTIVE, 1);
        return db.insert(TABLE_HABITS, null, cv);
    }

    private void insertCompletionRow(SQLiteDatabase db, long habitId, String date, String status) {
        if (habitId <= 0) return;
        ContentValues cv = new ContentValues();
        cv.put(COL_COMP_HABIT_ID, habitId);
        cv.put(COL_COMPLETION_DATE, date);
        cv.put(COL_COMPLETION_STATUS, status);
        db.insertWithOnConflict(TABLE_COMPLETIONS, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMPLETIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HABITS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SETTINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }
}
