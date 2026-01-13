package com.example.myandroidapp.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class Task {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String title;
    public String details; // checklist lines as newline-separated
    public long dueAt; // epoch millis
    public boolean completed;
    public String photoPath;
    public boolean synced;

    public Task(String title, String details, long dueAt) {
        this.title = title;
        this.details = details;
        this.dueAt = dueAt;
        this.completed = false;
        this.photoPath = null;
        this.synced = false;
    }
}
