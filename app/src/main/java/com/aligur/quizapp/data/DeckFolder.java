package com.aligur.quizapp.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.Ignore;

@Entity(
    tableName = "deck_folders",
    primaryKeys = {"deckId", "folderId"},
    foreignKeys = {
        @ForeignKey(
            entity = Deck.class,
            parentColumns = "id",
            childColumns = "deckId",
            onDelete = ForeignKey.CASCADE
        ),
        @ForeignKey(
            entity = Folder.class,
            parentColumns = "id",
            childColumns = "folderId",
            onDelete = ForeignKey.CASCADE
        )
    },
    indices = {
        @Index("deckId"),
        @Index("folderId")
    }
)
public class DeckFolder {
    public long deckId;
    public int folderId;
    public long addedAt;
    
    public DeckFolder() {}
    
    @Ignore
    public DeckFolder(long deckId, int folderId) {
        this.deckId = deckId;
        this.folderId = folderId;
        this.addedAt = System.currentTimeMillis();
    }
} 