package com.example.smartreminderapp.worker;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.smartreminderapp.database.DBHelper;
import com.example.smartreminderapp.model.ReminderModel;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Worker class to handle background reminder checks.
 * Triggers a notification at the exact scheduled time (within a tolerance window).
 */
public class ReminderWorker extends Worker {

    private static final String TAG = "ReminderWorker_Debug";
    private static final String CHANNEL_ID = "SMART_REMINDER_CHANNEL";

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d(TAG, "Worker execution started at: " + SimpleDateFormat.getDateTimeInstance().format(new Date()));

        DBHelper dbHelper = new DBHelper(getApplicationContext());
        List<ReminderModel> reminders = dbHelper.getAllReminders();

        // 1. Get current system time
        long currentTimeMillis = System.currentTimeMillis();
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        
        Log.d(TAG, "Current System Time: " + timeFormat.format(new Date(currentTimeMillis)));

        for (ReminderModel reminder : reminders) {
            // Only process reminders that are still "Pending"
            if (!"Pending".equalsIgnoreCase(reminder.getStatus())) {
                continue;
            }

            try {
                // 2. Parse reminder time string (e.g., "08:40 PM")
                Date parsedDate = timeFormat.parse(reminder.getTime());
                if (parsedDate == null) continue;

                // 3. Convert to Calendar object for TODAY'S date
                Calendar reminderCal = Calendar.getInstance();
                Calendar parsedCal = Calendar.getInstance();
                parsedCal.setTime(parsedDate);

                reminderCal.set(Calendar.HOUR_OF_DAY, parsedCal.get(Calendar.HOUR_OF_DAY));
                reminderCal.set(Calendar.MINUTE, parsedCal.get(Calendar.MINUTE));
                reminderCal.set(Calendar.SECOND, 0);
                reminderCal.set(Calendar.MILLISECOND, 0);

                // 4. Target Trigger Time is now the EXACT reminder time
                long exactReminderTimeMillis = reminderCal.getTimeInMillis();

                // DEBUGGING LOGS
                Log.d(TAG, "---------------------------------------------");
                Log.d(TAG, "Reminder: " + reminder.getTitle());
                Log.d(TAG, "Scheduled Time: " + reminder.getTime());
                Log.d(TAG, "Current Time: " + timeFormat.format(new Date(currentTimeMillis)));

                // 5. Comparison logic with ±2 minutes tolerance
                // This window handles the inexact timing of WorkManager
                long diff = Math.abs(currentTimeMillis - exactReminderTimeMillis);
                long tolerance = 2 * 60 * 1000; // 2 minutes in milliseconds

                Log.d(TAG, "Time Difference: " + (diff / 1000) + " seconds");

                if (diff <= tolerance) {
                    Log.d(TAG, "MATCH FOUND! Triggering notification.");
                    sendNotification(reminder.getTitle(), reminder.getDescription());

                    // 6. Prevent duplicates: mark as "Notified" in database
                    dbHelper.updateReminderStatus(reminder.getId(), "Notified");
                } else {
                    Log.d(TAG, "Out of tolerance range. No notification triggered.");
                }

            } catch (ParseException e) {
                Log.e(TAG, "Time parsing error for: " + reminder.getTitle() + " Value: " + reminder.getTime(), e);
            }
        }

        return Result.success();
    }

    private void sendNotification(String title, String message) {
        NotificationManager notificationManager = (NotificationManager) getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Reminder Alerts", NotificationManager.IMPORTANCE_HIGH);
            notificationManager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(getApplicationContext(), CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message != null ? message : "Time for your reminder!")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }
}
