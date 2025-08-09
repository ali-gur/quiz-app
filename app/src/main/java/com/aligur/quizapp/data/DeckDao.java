package com.aligur.quizapp.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;
import androidx.room.Update;

import java.util.List;

@Dao
public interface DeckDao {
    @Insert
    long insert(Deck deck);

    @Update
    void update(Deck deck);

    @Delete
    void delete(Deck deck);

    @Query("SELECT * FROM decks ORDER BY name ASC")
    List<Deck> getAllDecks();

    @Query("SELECT * FROM decks WHERE id = :id")
    Deck getDeckById(long id);

    @Query("SELECT * FROM decks WHERE name = :name LIMIT 1")
    Deck getDeckByName(String name);

    @Query("DELETE FROM decks")
    void deleteAll();

    @Query("SELECT COUNT(*) FROM decks")
    int getDeckCount();

    // Alias for update method
    default void updateDeck(Deck deck) {
        update(deck);
    }

    // Alias for insert method
    default long insertDeck(Deck deck) {
        return insert(deck);
    }
} 