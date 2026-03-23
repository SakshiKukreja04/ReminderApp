package com.example.smartreminderapp.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartreminderapp.R;
import com.example.smartreminderapp.adapter.ReminderAdapter;
import com.example.smartreminderapp.database.DBHelper;
import com.example.smartreminderapp.model.ReminderModel;

import java.util.List;

/**
 * Activity to display all reminders using a RecyclerView.
 */
public class ViewRemindersActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ReminderAdapter adapter;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_reminders);

        // 1. Initialize Database Helper
        dbHelper = new DBHelper(this);

        // 2. Setup RecyclerView
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 3. Load Data and set Adapter
        loadReminders();
    }

    private void loadReminders() {
        // Fetch all reminders from SQLite
        List<ReminderModel> reminderList = dbHelper.getAllReminders();

        if (reminderList.isEmpty()) {
            Toast.makeText(this, "No reminders found!", Toast.LENGTH_SHORT).show();
        } else {
            // Initialize and set the adapter
            adapter = new ReminderAdapter(reminderList);
            recyclerView.setAdapter(adapter);
        }
    }
}
