package com.aligur.quizapp.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;

@Entity(tableName = "quiz_sessions")
public class QuizSession {
    @PrimaryKey(autoGenerate = true)
    public long id;
    
    @ColumnInfo(name = "deck_name")
    public String deckName;
    
    @ColumnInfo(name = "question_type")
    public String questionType;
    
    @ColumnInfo(name = "difficulty")
    public String difficulty;
    
    @ColumnInfo(name = "total_questions")
    public int totalQuestions;
    
    @ColumnInfo(name = "correct_answers")
    public int correctAnswers;
    
    @ColumnInfo(name = "wrong_answers")
    public int wrongAnswers;
    
    @ColumnInfo(name = "success_rate")
    public double successRate;
    
    @ColumnInfo(name = "duration_ms")
    public long durationMs;
    
    @ColumnInfo(name = "start_time")
    public long startTime;
    
    @ColumnInfo(name = "end_time")
    public long endTime;
    
    public QuizSession(String deckName, String questionType, String difficulty, 
                      int totalQuestions, int correctAnswers, int wrongAnswers, 
                      double successRate, long durationMs, long startTime, long endTime) {
        this.deckName = deckName;
        this.questionType = questionType;
        this.difficulty = difficulty;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
        this.wrongAnswers = wrongAnswers;
        this.successRate = successRate;
        this.durationMs = durationMs;
        this.startTime = startTime;
        this.endTime = endTime;
    }
    
    // Getter methods for ViewModels
    public double getSuccessRate() {
        return successRate;
    }
    
    public int getCorrectAnswers() {
        return correctAnswers;
    }
    
    public int getWrongAnswers() {
        return wrongAnswers;
    }
    
    public long getStartTime() {
        return startTime;
    }
    
    public long getQuizDuration() {
        return durationMs;
    }
} 