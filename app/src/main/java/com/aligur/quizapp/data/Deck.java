package com.aligur.quizapp.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.Ignore;

@Entity(tableName = "decks")
public class Deck {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String name;
    public String description;
    public long createdAt;
    public long updatedAt;

    @Ignore
    public Deck(String name, String description) {
        this.name = name;
        this.description = description;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    public Deck() {
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }
} 