package com.habittracker.app.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.habittracker.app.database.HabitDatabaseHelper;
import com.habittracker.app.models.User;
import com.habittracker.app.utilities.PasswordUtils;

public class UserRepository {
    private final HabitDatabaseHelper dbHelper;

    public UserRepository(Context context) {
        this.dbHelper = HabitDatabaseHelper.getInstance(context);
    }

    public long registerUser(String name, String email, String username, String plainPassword) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(HabitDatabaseHelper.COL_NAME, name.trim());
        cv.put(HabitDatabaseHelper.COL_EMAIL, email.trim().toLowerCase());
        cv.put(HabitDatabaseHelper.COL_USERNAME, username.trim().toLowerCase());
        cv.put(HabitDatabaseHelper.COL_PASSWORD_HASH, PasswordUtils.hashPassword(plainPassword));
        return db.insert(HabitDatabaseHelper.TABLE_USERS, null, cv);
    }

    public boolean isEmailOrUsernameTaken(String email, String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT " + HabitDatabaseHelper.COL_USER_ID + " FROM " + HabitDatabaseHelper.TABLE_USERS
                        + " WHERE LOWER(" + HabitDatabaseHelper.COL_EMAIL + ")=? OR LOWER(" + HabitDatabaseHelper.COL_USERNAME + ")=?",
                new String[]{email.trim().toLowerCase(), username.trim().toLowerCase()})) {
            return c.moveToFirst();
        }
    }

    public User authenticate(String usernameOrEmail, String plainPassword) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String key = usernameOrEmail.trim().toLowerCase();
        try (Cursor c = db.rawQuery(
                "SELECT * FROM " + HabitDatabaseHelper.TABLE_USERS
                        + " WHERE LOWER(" + HabitDatabaseHelper.COL_USERNAME + ")=? OR LOWER(" + HabitDatabaseHelper.COL_EMAIL + ")=?",
                new String[]{key, key})) {
            if (c.moveToFirst()) {
                User u = mapCursorToUser(c);
                if (PasswordUtils.verifyPassword(plainPassword, u.getPasswordHash())) {
                    return u;
                }
            }
        }
        return null;
    }

    public User findByEmailAndUsername(String email, String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT * FROM " + HabitDatabaseHelper.TABLE_USERS
                        + " WHERE LOWER(" + HabitDatabaseHelper.COL_EMAIL + ")=? AND LOWER(" + HabitDatabaseHelper.COL_USERNAME + ")=?",
                new String[]{email.trim().toLowerCase(), username.trim().toLowerCase()})) {
            if (c.moveToFirst()) {
                return mapCursorToUser(c);
            }
        }
        return null;
    }

    public User getUserById(long userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT * FROM " + HabitDatabaseHelper.TABLE_USERS + " WHERE " + HabitDatabaseHelper.COL_USER_ID + "=?",
                new String[]{String.valueOf(userId)})) {
            if (c.moveToFirst()) {
                return mapCursorToUser(c);
            }
        }
        return null;
    }

    public boolean updatePassword(long userId, String newPlainPassword) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(HabitDatabaseHelper.COL_PASSWORD_HASH, PasswordUtils.hashPassword(newPlainPassword));
        int rows = db.update(HabitDatabaseHelper.TABLE_USERS, cv,
                HabitDatabaseHelper.COL_USER_ID + "=?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    public boolean updateName(long userId, String newName) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(HabitDatabaseHelper.COL_NAME, newName.trim());
        int rows = db.update(HabitDatabaseHelper.TABLE_USERS, cv,
                HabitDatabaseHelper.COL_USER_ID + "=?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    private User mapCursorToUser(Cursor c) {
        User u = new User();
        u.setUserId(c.getLong(c.getColumnIndexOrThrow(HabitDatabaseHelper.COL_USER_ID)));
        u.setName(c.getString(c.getColumnIndexOrThrow(HabitDatabaseHelper.COL_NAME)));
        u.setEmail(c.getString(c.getColumnIndexOrThrow(HabitDatabaseHelper.COL_EMAIL)));
        u.setUsername(c.getString(c.getColumnIndexOrThrow(HabitDatabaseHelper.COL_USERNAME)));
        u.setPasswordHash(c.getString(c.getColumnIndexOrThrow(HabitDatabaseHelper.COL_PASSWORD_HASH)));
        return u;
    }
}
