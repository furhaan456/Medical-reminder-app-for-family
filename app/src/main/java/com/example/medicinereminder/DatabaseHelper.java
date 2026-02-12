package com.example.medicinereminder;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "MedicineReminder.db";
    private static final int DATABASE_VERSION = 2;

    // Medicines Table
    public static final String TABLE_MEDICINES = "medicines";
    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_DOSAGE = "dosage";
    public static final String COL_HOUR = "hour";
    public static final String COL_MINUTE = "minute";
    public static final String COL_ENABLED = "enabled";
    public static final String COL_IS_DAILY = "is_daily";

    // Logs Table
    public static final String TABLE_LOGS = "logs";
    public static final String COL_LOG_ID = "id";
    public static final String COL_MEDICINE_ID = "medicine_id";
    public static final String COL_DATE = "date"; // Format: YYYY-MM-DD
    public static final String COL_STATUS = "status"; // 1 = Taken

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createMedicinesTable = "CREATE TABLE " + TABLE_MEDICINES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT, " +
                COL_DOSAGE + " TEXT, " +
                COL_HOUR + " INTEGER, " +
                COL_MINUTE + " INTEGER, " +
                COL_ENABLED + " INTEGER, " +
                COL_IS_DAILY + " INTEGER)";

        String createLogsTable = "CREATE TABLE " + TABLE_LOGS + " (" +
                COL_LOG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MEDICINE_ID + " INTEGER, " +
                COL_DATE + " TEXT, " +
                COL_STATUS + " INTEGER, " +
                "FOREIGN KEY(" + COL_MEDICINE_ID + ") REFERENCES " + TABLE_MEDICINES + "(" + COL_ID + "))";

        db.execSQL(createMedicinesTable);
        db.execSQL(createLogsTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MEDICINES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LOGS);
        onCreate(db);
    }

    public long addMedicine(Medicine medicine) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAME, medicine.getName());
        values.put(COL_DOSAGE, medicine.getDosage());
        values.put(COL_HOUR, medicine.getHour());
        values.put(COL_MINUTE, medicine.getMinute());
        values.put(COL_ENABLED, medicine.isEnabled() ? 1 : 0);
        values.put(COL_IS_DAILY, medicine.isDaily() ? 1 : 0);
        long id = db.insert(TABLE_MEDICINES, null, values);
        db.close();
        return id;
    }

    public List<Medicine> getAllMedicines() {
        List<Medicine> medicineList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_MEDICINES, null);

        if (cursor.moveToFirst()) {
            do {
                Medicine medicine = new Medicine();
                medicine.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                medicine.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)));
                medicine.setDosage(cursor.getString(cursor.getColumnIndexOrThrow(COL_DOSAGE)));
                medicine.setHour(cursor.getInt(cursor.getColumnIndexOrThrow(COL_HOUR)));
                medicine.setMinute(cursor.getInt(cursor.getColumnIndexOrThrow(COL_MINUTE)));
                medicine.setEnabled(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ENABLED)) == 1);
                // Handle new column carefully in case of issues, but since we drop tables on
                // upgrade it's fine
                medicine.setDaily(cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_DAILY)) == 1);

                // Check if taken today
                medicine.setTakenToday(isTakenToday(medicine.getId()));

                medicineList.add(medicine);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return medicineList;
    }

    public void markTaken(int medicineId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MEDICINE_ID, medicineId);
        values.put(COL_DATE, getTodayDate());
        values.put(COL_STATUS, 1);
        db.insert(TABLE_LOGS, null, values);
        db.close();
    }

    public boolean isTakenToday(int medicineId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String date = getTodayDate();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_LOGS + " WHERE " + COL_MEDICINE_ID + "=? AND " + COL_DATE + "=?",
                new String[] { String.valueOf(medicineId), date });
        boolean taken = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return taken;
    }

    public Medicine getMedicine(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MEDICINES, null, COL_ID + "=?", new String[] { String.valueOf(id) }, null, null,
                null);
        if (cursor != null)
            cursor.moveToFirst();

        Medicine medicine = new Medicine(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DOSAGE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_HOUR)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_MINUTE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_ENABLED)) == 1,
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_DAILY)) == 1);
        cursor.close();
        return medicine;
    }

    private String getTodayDate() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }
}
