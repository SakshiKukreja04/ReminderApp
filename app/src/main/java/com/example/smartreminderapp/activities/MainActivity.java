package com.example.smartreminderapp.activities;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.sqlite.SQLiteDatabase;
import android.location.Address;
import android.location.Geocoder;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.example.smartreminderapp.R;
import com.example.smartreminderapp.database.DBHelper;
import com.example.smartreminderapp.model.ReminderModel;
import com.example.smartreminderapp.worker.ReminderWorker;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.io.IOException;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * MainActivity: Handles UI for adding reminders and sets up Periodic WorkManager.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity_DEBUG";

    private EditText etTitle, etDescription, etTime;
    private TextView tvLocation;
    private Button btnGetLocation, btnAddReminder, btnViewReminders;

    private DBHelper dbHelper;
    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_CODE = 1000;
    private static final int NOTIFICATION_PERMISSION_CODE = 1001;

    private SQLiteDatabase inspectionDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        inspectionDatabase = dbHelper.getWritableDatabase();

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etTime = findViewById(R.id.etTime);
        tvLocation = findViewById(R.id.tvLocation);
        btnGetLocation = findViewById(R.id.btnGetLocation);
        btnAddReminder = findViewById(R.id.btnAddReminder);
        btnViewReminders = findViewById(R.id.btnViewReminders);

        btnGetLocation.setOnClickListener(v -> requestLocationPermission());
        btnAddReminder.setOnClickListener(v -> handleAddReminder());
        btnViewReminders.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ViewRemindersActivity.class);
            startActivity(intent);
        });

        etTime.setOnClickListener(v -> showTimePickerDialog());

        // ---------------------------------------------------------
        // WORKMANAGER SETUP (Periodic Task)
        // ---------------------------------------------------------
        startBackgroundWorker();

        checkNotificationPermission();
    }

    /**
     * Requirement: PeriodicWorkRequest with 10-minute interval.
     * Note: Android clamps this to 15 minutes for battery optimization.
     */
    private void startBackgroundWorker() {
        // Roll No 29 % 4 = 1 -> Interval = 10 minutes
        int intervalMinutes = 10;

        PeriodicWorkRequest reminderRequest = new PeriodicWorkRequest.Builder(
                ReminderWorker.class, intervalMinutes, TimeUnit.MINUTES)
                .build();

        // Unique work ensures we don't have multiple workers running at once
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "SmartReminderTask",
                ExistingPeriodicWorkPolicy.UPDATE, // Updates worker if interval changes
                reminderRequest
        );
        Log.d(TAG, "PeriodicWorkRequest scheduled for " + intervalMinutes + " minutes.");
    }

    private void showTimePickerDialog() {
        final Calendar c = Calendar.getInstance();
        int hour = c.get(Calendar.HOUR_OF_DAY);
        int minute = c.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, hourOfDay, minuteSet) -> {
                    String am_pm = (hourOfDay < 12) ? "am" : "pm";
                    int hr = (hourOfDay == 0 || hourOfDay == 12) ? 12 : hourOfDay % 12;
                    String timeString = String.format(Locale.getDefault(), "%02d:%02d %s", hr, minuteSet, am_pm);
                    etTime.setText(timeString);
                }, hour, minute, false);

        timePickerDialog.show();
    }

    private void handleAddReminder() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String time = etTime.getText().toString().trim();
        String location = tvLocation.getText().toString().trim();

        if (title.isEmpty() || time.isEmpty()) {
            Toast.makeText(this, "Title and Time are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        ReminderModel newReminder = new ReminderModel();
        newReminder.setTitle(title);
        newReminder.setDescription(description.isEmpty() ? "No Description" : description);
        newReminder.setTime(time);
        newReminder.setLocation(location);
        newReminder.setStatus("Pending");

        long id = dbHelper.insertReminder(newReminder);
        if (id != -1) {
            Toast.makeText(this, "Reminder Saved! Will notify at exact time.", Toast.LENGTH_SHORT).show();
            clearForm();
        }
    }

    private void clearForm() {
        etTitle.setText("");
        etDescription.setText("");
        etTime.setText("");
        tvLocation.setText("Latitude: -, Longitude: -");
    }

    private void requestLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_CODE);
        } else {
            fetchLocation();
        }
    }

    private void fetchLocation() {
        tvLocation.setText("Fetching location...");
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                double lat = location.getLatitude();
                double lon = location.getLongitude();
                tvLocation.setText(String.format(Locale.getDefault(), "Lat: %.4f, Lng: %.4f", lat, lon));
            } else {
                tvLocation.setText("Location not found");
            }
        });
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_CODE);
            }
        }
    }
}
