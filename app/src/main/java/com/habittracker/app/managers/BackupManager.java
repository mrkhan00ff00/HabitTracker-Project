package com.habittracker.app.managers;

import android.content.Context;

import com.habittracker.app.database.HabitDatabaseHelper;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;

public class BackupManager {
    private final Context context;

    public BackupManager(Context context) {
        this.context = context.getApplicationContext();
    }

    public boolean backupDatabase() {
        File dbFile = context.getDatabasePath(HabitDatabaseHelper.DATABASE_NAME);
        File backupDir = new File(context.getFilesDir(), "backups");
        if (!backupDir.exists()) {
            backupDir.mkdirs();
        }
        File backupFile = new File(backupDir, HabitDatabaseHelper.DATABASE_NAME + ".bak");
        return copyFile(dbFile, backupFile);
    }

    public boolean restoreDatabase() {
        File dbFile = context.getDatabasePath(HabitDatabaseHelper.DATABASE_NAME);
        File backupFile = new File(new File(context.getFilesDir(), "backups"), HabitDatabaseHelper.DATABASE_NAME + ".bak");
        if (!backupFile.exists()) {
            return false;
        }
        return copyFile(backupFile, dbFile);
    }

    private boolean copyFile(File src, File dst) {
        if (!src.exists()) return false;
        try (FileInputStream in = new FileInputStream(src);
             FileOutputStream out = new FileOutputStream(dst);
             FileChannel srcChannel = in.getChannel();
             FileChannel dstChannel = out.getChannel()) {
            dstChannel.transferFrom(srcChannel, 0, srcChannel.size());
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
