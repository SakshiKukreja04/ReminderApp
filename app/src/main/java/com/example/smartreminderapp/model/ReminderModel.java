package com.example.smartreminderapp.model;

/**
 * Model class representing a Reminder entity.
 */
public class ReminderModel {
    private int id;
    private String title;
    private String description;
    private String location;
    private String time;
    private String status;

    public ReminderModel() {}

    public ReminderModel(int id, String title, String description, String location, String time, String status) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.location = location;
        this.time = time;
        this.status = status;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
