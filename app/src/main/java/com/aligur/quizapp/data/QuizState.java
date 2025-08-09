package com.aligur.quizapp.data;

import java.io.Serializable;
import java.util.List;

public class QuizState implements Serializable {
    private String questionType;
    private String selectedDeck;
    private int difficulty;
    private int questionCount;
    private List<MultipleChoiceQuestion> selectedQuestions;
    private int currentQuestionIndex;
    private int correctAnswers;
    private int wrongAnswers;
    private long startTime;
    private List<Integer> userSelectedOptions; // Track user's selected option (0-3) for review

    public QuizState(String questionType, String selectedDeck, int difficulty, int questionCount) {
        this.questionType = questionType;
        this.selectedDeck = selectedDeck;
        this.difficulty = difficulty;
        this.questionCount = questionCount;
        this.currentQuestionIndex = 0;
        this.correctAnswers = 0;
        this.wrongAnswers = 0;
        this.startTime = System.currentTimeMillis();
        this.userSelectedOptions = new java.util.ArrayList<>();
    }

    // Getters and setters
    public String getQuestionType() { return questionType; }
    public void setQuestionType(String questionType) { this.questionType = questionType; }

    public String getSelectedDeck() { return selectedDeck; }
    public void setSelectedDeck(String selectedDeck) { this.selectedDeck = selectedDeck; }

    public int getDifficulty() { return difficulty; }
    public void setDifficulty(int difficulty) { this.difficulty = difficulty; }

    public int getQuestionCount() { return questionCount; }
    public void setQuestionCount(int questionCount) { this.questionCount = questionCount; }

    public List<MultipleChoiceQuestion> getSelectedQuestions() { return selectedQuestions; }
    public void setSelectedQuestions(List<MultipleChoiceQuestion> selectedQuestions) { 
        this.selectedQuestions = selectedQuestions; 
    }

    public int getCurrentQuestionIndex() { return currentQuestionIndex; }
    public void setCurrentQuestionIndex(int currentQuestionIndex) { this.currentQuestionIndex = currentQuestionIndex; }

    public int getCorrectAnswers() { return correctAnswers; }
    public void setCorrectAnswers(int correctAnswers) { this.correctAnswers = correctAnswers; }

    public int getWrongAnswers() { return wrongAnswers; }
    public void setWrongAnswers(int wrongAnswers) { this.wrongAnswers = wrongAnswers; }

    public long getStartTime() { return startTime; }
    public void setStartTime(long startTime) { this.startTime = startTime; }

    public List<Integer> getUserSelectedOptions() { return userSelectedOptions; }
    public void setUserSelectedOptions(List<Integer> userSelectedOptions) { this.userSelectedOptions = userSelectedOptions; }

    // Helper methods
    public boolean hasMoreQuestions() {
        return selectedQuestions != null && currentQuestionIndex < selectedQuestions.size();
    }

    public MultipleChoiceQuestion getCurrentQuestion() {
        if (selectedQuestions != null && currentQuestionIndex < selectedQuestions.size()) {
            return selectedQuestions.get(currentQuestionIndex);
        }
        return null;
    }

    public void nextQuestion() {
        if (selectedQuestions != null && currentQuestionIndex < selectedQuestions.size()) {
            currentQuestionIndex++;
        }
    }

    public void recordAnswer(int selectedOption, boolean isCorrect) {
        if (isCorrect) {
            correctAnswers++;
        } else {
            wrongAnswers++;
        }
        userSelectedOptions.add(selectedOption);
    }

    public double getSuccessRate() {
        int total = correctAnswers + wrongAnswers;
        return total > 0 ? (double) correctAnswers / total * 100 : 0;
    }

    public long getQuizDuration() {
        return System.currentTimeMillis() - startTime;
    }
} 