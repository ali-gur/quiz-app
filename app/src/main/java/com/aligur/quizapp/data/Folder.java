package com.aligur.quizapp.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.Ignore;

@Entity(tableName = "folders")
public class Folder {
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    public String name;
    public String description;
    public long createdAt;
    public long updatedAt;
    
    public Folder() {}
    
    @Ignore
    public Folder(String name, String description) {
        this.name = name;
        this.description = description;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }
} 

