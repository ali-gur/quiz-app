package com.aligur.quizapp.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MultipleChoiceQuestionDao {
    @Insert
    long insert(MultipleChoiceQuestion question);

    @Update
    void update(MultipleChoiceQuestion question);

    @Delete
    void delete(MultipleChoiceQuestion question);

    @Query("SELECT * FROM multiple_choice_questions WHERE deckId = :deckId ORDER BY id ASC")
    List<MultipleChoiceQuestion> getQuestionsByDeck(long deckId);

    @Query("SELECT * FROM multiple_choice_questions WHERE id = :id")
    MultipleChoiceQuestion getQuestionById(long id);

    @Query("SELECT * FROM multiple_choice_questions ORDER BY id ASC")
    List<MultipleChoiceQuestion> getAllQuestions();

    @Query("DELETE FROM multiple_choice_questions")
    void deleteAll();

    @Query("SELECT COUNT(*) FROM multiple_choice_questions WHERE deckId = :deckId AND difficulty = :difficulty")
    int getQuestionCountByDeckAndDifficulty(long deckId, String difficulty);

    @Query("SELECT * FROM multiple_choice_questions WHERE deckId = :deckId AND difficulty = :difficulty ORDER BY id ASC")
    List<MultipleChoiceQuestion> getQuestionsByDeckAndDifficulty(long deckId, String difficulty);

    @Query("SELECT COUNT(*) FROM multiple_choice_questions mq " +
           "INNER JOIN decks d ON mq.deckId = d.id " +
           "WHERE d.name = :deckName")
    int getQuestionCountByDeck(String deckName);

    @Query("SELECT COUNT(*) FROM multiple_choice_questions WHERE deckId = :deckId")
    int getQuestionCountByDeckId(long deckId);

    @Query("SELECT COUNT(*) FROM multiple_choice_questions")
    int getQuestionCount();
} 