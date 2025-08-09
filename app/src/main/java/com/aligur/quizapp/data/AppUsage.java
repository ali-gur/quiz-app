package com.aligur.quizapp.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.Ignore;

@Entity(tableName = "app_usage")
public class AppUsage {
    @PrimaryKey(autoGenerate = true)
    public long id;
    
    public long timestamp;
    public String action; // "app_open", "quiz_completed", etc.
    
    public AppUsage() {}
    
    @Ignore
    public AppUsage(long timestamp, String action) {
        this.timestamp = timestamp;
        this.action = action;
    }
} 