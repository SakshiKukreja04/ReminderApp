package com.example.smartreminderapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.smartreminderapp.model.ReminderModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Database Helper class to manage SQLite database operations.
 */
public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ReminderDB_29";
    private static final int DATABASE_VERSION = 1;
    public static final String TABLE_NAME = "reminder_29";
    private static final String TAG = "DBHelper_DEBUG";

    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_TIME = "time";
    public static final String COL_LOCATION = "location";
    public static final String COL_STATUS = "status";

    // Static database instance to keep connection alive for inspection
    private static SQLiteDatabase activeDatabase;

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT, "
                + COL_DESCRIPTION + " TEXT, "
                + COL_TIME + " TEXT, "
                + COL_LOCATION + " TEXT, "
                + COL_STATUS + " TEXT)";
        db.execSQL(CREATE_TABLE);
        Log.d(TAG, "Database and table created");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    /**
     * Method to keep the database connection open for inspection.
     */
    public void openForInspection() {
        if (activeDatabase == null || !activeDatabase.isOpen()) {
            activeDatabase = this.getWritableDatabase();
            Log.d(TAG, "Database connection opened for inspection");
        }
    }

    public long insertReminder(ReminderModel reminder) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COL_TITLE, reminder.getTitle());
        values.put(COL_DESCRIPTION, reminder.getDescription() != null ? reminder.getDescription() : "No Description");
        values.put(COL_TIME, reminder.getTime());
        values.put(COL_LOCATION, reminder.getLocation());
        values.put(COL_STATUS, reminder.getStatus());

        long id = db.insert(TABLE_NAME, null, values);
        Log.d(TAG, "Inserted reminder with ID: " + id);
        // Note: We don't close here if we want to see it in inspector instantly, 
        // but for safety, the singleton activeDatabase handles keeping it open.
        return id;
    }

    public void updateReminderStatus(int id, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STATUS, status);
        int rows = db.update(TABLE_NAME, values, COL_ID + " = ?", new String[]{String.valueOf(id)});
        Log.d(TAG, "Updated status for ID " + id + ". Rows affected: " + rows);
    }

    public List<ReminderModel> getAllReminders() {
        List<ReminderModel> reminderList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_NAME + " ORDER BY " + COL_ID + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                ReminderModel reminder = new ReminderModel();
                reminder.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                reminder.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)));
                reminder.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)));
                reminder.setTime(cursor.getString(cursor.getColumnIndexOrThrow(COL_TIME)));
                reminder.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION)));
                reminder.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS)));
                
                reminderList.add(reminder);
            } while (cursor.moveToNext());
        }

        Log.d(TAG, "Fetched " + reminderList.size() + " reminders");
        cursor.close();
        return reminderList;
    }

    public void deleteReminder(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, COL_ID + " = ?", new String[]{String.valueOf(id)});
        Log.d(TAG, "Deleted reminder with ID: " + id);
    }
}
