package com.aligur.quizapp.data;

import android.util.Log;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {Deck.class, MultipleChoiceQuestion.class, QuizSession.class, Folder.class, DeckFolder.class, AppUsage.class}, version = 6)
@TypeConverters({OptionsConverter.class})
public abstract class AppDatabase extends RoomDatabase {
    public abstract DeckDao deckDao();
    public abstract MultipleChoiceQuestionDao multipleChoiceQuestionDao();
    public abstract QuizSessionDao quizSessionDao();
    public abstract FolderDao folderDao();
    public abstract AppUsageDao appUsageDao();
    public abstract DeckFolderDao deckFolderDao();

    // Migration from version 1 to 2
    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            Log.d("AppDatabase", "Running migration 1->2");
            // Create the quiz_sessions table
            database.execSQL(
                "CREATE TABLE IF NOT EXISTS `quiz_sessions` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`deck_name` TEXT, " +
                "`question_type` TEXT, " +
                "`difficulty` TEXT, " +
                "`total_questions` INTEGER NOT NULL, " +
                "`correct_answers` INTEGER NOT NULL, " +
                "`wrong_answers` INTEGER NOT NULL, " +
                "`success_rate` REAL NOT NULL, " +
                "`duration_ms` INTEGER NOT NULL, " +
                "`start_time` INTEGER NOT NULL, " +
                "`end_time` INTEGER NOT NULL)"
            );
            Log.d("AppDatabase", "Migration 1->2 completed");
        }
    };
    
    // Migration from version 2 to 3
    public static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            Log.d("AppDatabase", "Running migration 2->3");
            // Create the folders table
            database.execSQL(
                "CREATE TABLE IF NOT EXISTS `folders` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`name` TEXT, " +
                "`description` TEXT, " +
                "`createdAt` INTEGER NOT NULL, " +
                "`updatedAt` INTEGER NOT NULL)"
            );
            
            // Create the deck_folders table
            database.execSQL(
                "CREATE TABLE IF NOT EXISTS `deck_folders` (" +
                "`deckId` INTEGER NOT NULL, " +
                "`folderId` INTEGER NOT NULL, " +
                "`addedAt` INTEGER NOT NULL, " +
                "PRIMARY KEY(`deckId`, `folderId`), " +
                "FOREIGN KEY(`deckId`) REFERENCES `decks`(`id`) ON DELETE CASCADE, " +
                "FOREIGN KEY(`folderId`) REFERENCES `folders`(`id`) ON DELETE CASCADE)"
            );
            
            // Create indices for better performance
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_deck_folders_deckId` ON `deck_folders` (`deckId`)");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_deck_folders_folderId` ON `deck_folders` (`folderId`)");
            Log.d("AppDatabase", "Migration 2->3 completed");
        }
    };
    
    // Migration from version 3 to 4
    public static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            Log.d("AppDatabase", "Running migration 3->4");
            // The deckId column is already INTEGER which can store long values
            // This migration is mainly for version tracking and any future changes
            // No actual schema changes needed since SQLite INTEGER can handle both int and long
            Log.d("AppDatabase", "Migration 3->4 completed");
        }
    };
    
    // Migration from version 4 to 5
    public static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            Log.d("AppDatabase", "Running migration 4->5");
            
            // Add createdAt and updatedAt columns to the decks table
            database.execSQL("ALTER TABLE `decks` ADD COLUMN `createdAt` INTEGER NOT NULL DEFAULT 0");
            database.execSQL("ALTER TABLE `decks` ADD COLUMN `updatedAt` INTEGER NOT NULL DEFAULT 0");
            
            // Update existing records with current timestamp
            long currentTime = System.currentTimeMillis();
            database.execSQL("UPDATE `decks` SET `createdAt` = ?, `updatedAt` = ?", new Object[]{currentTime, currentTime});
            
            Log.d("AppDatabase", "Migration 4->5 completed");
        }
    };
    
    // Migration from version 5 to 6
    public static final Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            Log.d("AppDatabase", "Running migration 5->6");
            
            // Create the app_usage table
            database.execSQL(
                "CREATE TABLE IF NOT EXISTS `app_usage` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`timestamp` INTEGER NOT NULL, " +
                "`action` TEXT)"
            );
            
            Log.d("AppDatabase", "Migration 5->6 completed");
        }
    };
    
    // Helper method to get database builder with migrations
    public static RoomDatabase.Builder<AppDatabase> getDatabaseBuilder(android.content.Context context) {
        return Room.databaseBuilder(context, AppDatabase.class, "quiz-db")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                .fallbackToDestructiveMigration(); // For development - allows destructive migrations if needed
    }
    
    // Method to verify database tables exist
    public static void verifyDatabaseTables(SupportSQLiteDatabase database) {
        try {
            // Check if folders table exists
            database.execSQL("SELECT COUNT(*) FROM folders");
            Log.d("AppDatabase", "folders table exists");
            
            // Check if deck_folders table exists
            database.execSQL("SELECT COUNT(*) FROM deck_folders");
            Log.d("AppDatabase", "deck_folders table exists");
            
        } catch (Exception e) {
            Log.e("AppDatabase", "Database verification failed", e);
        }
    }
} 