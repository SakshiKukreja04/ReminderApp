package com.example.smartreminderapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartreminderapp.R;
import com.example.smartreminderapp.model.ReminderModel;

import java.util.List;

/**
 * Adapter class to bind Reminder data to the RecyclerView.
 */
public class ReminderAdapter extends RecyclerView.Adapter<ReminderAdapter.ReminderViewHolder> {

    private List<ReminderModel> reminderList;

    public ReminderAdapter(List<ReminderModel> reminderList) {
        this.reminderList = reminderList;
    }

    @NonNull
    @Override
    public ReminderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the item layout (item_reminder.xml)
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reminder, parent, false);
        return new ReminderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReminderViewHolder holder, int position) {
        // Get the current reminder object
        ReminderModel reminder = reminderList.get(position);

        // Bind data to the UI components
        holder.tvTitle.setText(reminder.getTitle());
        holder.tvTime.setText("Time: " + reminder.getTime());
        holder.tvLocation.setText("Location: " + reminder.getLocation());
        holder.tvStatus.setText("Status: " + reminder.getStatus());
    }

    @Override
    public int getItemCount() {
        return reminderList.size();
    }

    // ViewHolder class to hold references to each item's views
    public static class ReminderViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvTime, tvLocation, tvStatus;

        public ReminderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvItemTitle);
            tvTime = itemView.findViewById(R.id.tvItemTime);
            tvLocation = itemView.findViewById(R.id.tvItemLocation);
            tvStatus = itemView.findViewById(R.id.tvItemStatus);
        }
    }
}
