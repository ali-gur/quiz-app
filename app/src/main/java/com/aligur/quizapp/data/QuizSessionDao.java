package com.aligur.quizapp.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;

import java.util.List;

@Dao
public interface QuizSessionDao {
    @Insert
    long insert(QuizSession session);

    @Query("SELECT * FROM quiz_sessions ORDER BY start_time DESC")
    List<QuizSession> getAllSessions();

    @Query("SELECT * FROM quiz_sessions WHERE deck_name = :deckName ORDER BY start_time DESC")
    List<QuizSession> getSessionsByDeck(String deckName);

    // New method for DeckDetailsActivity stats
    @Query("SELECT * FROM quiz_sessions WHERE deck_name = :deckName ORDER BY start_time DESC")
    List<QuizSession> getQuizSessionsByDeckSync(String deckName);

    @Query("SELECT * FROM quiz_sessions ORDER BY start_time DESC LIMIT :limit")
    List<QuizSession> getRecentQuizSessions(int limit);

    @Query("SELECT * FROM quiz_sessions WHERE difficulty = :difficulty ORDER BY start_time DESC")
    List<QuizSession> getSessionsByDifficulty(String difficulty);

    @Query("SELECT COUNT(*) FROM quiz_sessions")
    int getTotalSessions();

    @Query("SELECT AVG(success_rate) FROM quiz_sessions")
    double getAverageSuccessRate();

    @Query("DELETE FROM quiz_sessions")
    void deleteAll();
}