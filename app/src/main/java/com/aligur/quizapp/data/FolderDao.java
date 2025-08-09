package com.aligur.quizapp.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface FolderDao {
    @Query("SELECT * FROM folders ORDER BY name ASC")
    List<Folder> getAllFolders();
    
    @Query("SELECT * FROM folders WHERE id = :folderId")
    Folder getFolderById(int folderId);
    
    @Query("SELECT f.*, COUNT(df.deckId) as deckCount FROM folders f " +
           "LEFT JOIN deck_folders df ON f.id = df.folderId " +
           "GROUP BY f.id " +
           "ORDER BY f.name ASC")
    List<FolderWithDeckCount> getFoldersWithDeckCount();
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertFolder(Folder folder);
    
    @Update
    void updateFolder(Folder folder);
    
    @Delete
    void deleteFolder(Folder folder);
    
    @Query("DELETE FROM folders WHERE id = :folderId")
    void deleteFolderById(int folderId);
    
    @Query("SELECT COUNT(*) FROM folders")
    int getFolderCount();
    
    // Data class for folder with deck count
    class FolderWithDeckCount {
        public int id;
        public String name;
        public String description;
        public long createdAt;
        public long updatedAt;
        public int deckCount;
    }
} 