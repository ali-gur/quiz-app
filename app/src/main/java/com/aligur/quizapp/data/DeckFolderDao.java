package com.aligur.quizapp.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface DeckFolderDao {
    @Query("SELECT d.* FROM decks d " +
           "INNER JOIN deck_folders df ON d.id = df.deckId " +
           "WHERE df.folderId = :folderId " +
           "ORDER BY d.name ASC")
    List<Deck> getDecksInFolder(int folderId);
    
    @Query("SELECT f.* FROM folders f " +
           "INNER JOIN deck_folders df ON f.id = df.folderId " +
           "WHERE df.deckId = :deckId " +
           "ORDER BY f.name ASC")
    List<Folder> getFoldersForDeck(long deckId);
    
    @Query("SELECT COUNT(*) FROM deck_folders WHERE folderId = :folderId")
    int getDeckCountInFolder(int folderId);
    
    @Query("SELECT COUNT(*) FROM deck_folders WHERE deckId = :deckId")
    int getFolderCountForDeck(long deckId);
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertDeckFolder(DeckFolder deckFolder);
    
    @Delete
    void deleteDeckFolder(DeckFolder deckFolder);
    
    @Query("DELETE FROM deck_folders WHERE deckId = :deckId AND folderId = :folderId")
    void removeDeckFromFolder(long deckId, int folderId);
    
    @Query("DELETE FROM deck_folders WHERE folderId = :folderId")
    void removeAllDecksFromFolder(int folderId);
    
    @Query("DELETE FROM deck_folders WHERE deckId = :deckId")
    void removeDeckFromAllFolders(long deckId);
    
    @Query("SELECT EXISTS(SELECT 1 FROM deck_folders WHERE deckId = :deckId AND folderId = :folderId)")
    boolean isDeckInFolder(long deckId, int folderId);
} 