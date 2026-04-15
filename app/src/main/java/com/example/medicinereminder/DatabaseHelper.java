package com.example.medicinereminder;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * DatabaseHelper — kept as a minimal stub for build compatibility.
 *
 * All medicine data is now stored in MongoDB via the backend API.
 * This class no longer performs any real operations.
 * ReminderReceiver and other classes have been updated to NOT use this class.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "MedicineReminder.db";
    private static final int DATABASE_VERSION = 4; // Bumped to clear old SQLite data

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // No tables needed — data is in MongoDB
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // No-op — wipe old tables if any existed
        db.execSQL("DROP TABLE IF EXISTS medicines");
        db.execSQL("DROP TABLE IF EXISTS logs");
    }
}
