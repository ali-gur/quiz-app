package com.aligur.quizapp.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
import androidx.room.ColumnInfo;
import androidx.room.TypeConverters;
import java.io.Serializable;

@Entity(tableName = "multiple_choice_questions",
        foreignKeys = @ForeignKey(
            entity = Deck.class,
            parentColumns = "id",
            childColumns = "deckId",
            onDelete = ForeignKey.CASCADE
        ))
public class MultipleChoiceQuestion implements Serializable {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String questionText;
    public String correctAnswer;
    @TypeConverters(OptionsConverter.class)
    public String[] options;
    @ColumnInfo(name = "deckId")
    public long deckId;
    public String difficulty;
    // Stats
    public int timesSeen;
    public int timesCorrect;
    public int timesWrong;
    public int positiveStreak;
    public int negativeStreak;
    public long lastAnsweredAt;
    public boolean isFavorite;

    public MultipleChoiceQuestion(String questionText, String correctAnswer, String[] options, long deckId, String difficulty) {
        this.questionText = questionText;
        this.correctAnswer = correctAnswer;
        this.options = options;
        this.deckId = deckId;
        this.difficulty = difficulty;
        this.timesSeen = 0;
        this.timesCorrect = 0;
        this.timesWrong = 0;
        this.positiveStreak = 0;
        this.negativeStreak = 0;
        this.lastAnsweredAt = 0;
        this.isFavorite = false;
    }
} 