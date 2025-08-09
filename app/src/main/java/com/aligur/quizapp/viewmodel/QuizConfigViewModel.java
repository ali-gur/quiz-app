package com.aligur.quizapp.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.aligur.quizapp.data.Deck;
import com.aligur.quizapp.data.QuizRepository;
import java.util.List;
import android.view.View;

public class QuizConfigViewModel extends ViewModel {
    private final QuizRepository repository;
    private final LiveData<List<Deck>> decksLiveData;

    // Quiz config state
    private final MutableLiveData<String> selectedQuestionType = new MutableLiveData<>();
    private final MutableLiveData<Deck> selectedDeck = new MutableLiveData<>();
    private final MutableLiveData<String> selectedDifficulty = new MutableLiveData<>();
    private final MutableLiveData<Integer> questionCount = new MutableLiveData<>();

    public QuizConfigViewModel(QuizRepository repository) {
        this.repository = repository;
        this.decksLiveData = repository.getAllDecks();
    }

    public LiveData<List<Deck>> getDecks() {
        return decksLiveData;
    }

    public LiveData<String> getSelectedQuestionType() {
        return selectedQuestionType;
    }
    public void setSelectedQuestionType(String type) {
        selectedQuestionType.setValue(type);
    }

    public LiveData<Deck> getSelectedDeck() {
        return selectedDeck;
    }
    public void setSelectedDeck(Deck deck) {
        selectedDeck.setValue(deck);
    }

    public LiveData<String> getSelectedDifficulty() {
        return selectedDifficulty;
    }
    public void setSelectedDifficulty(String difficulty) {
        selectedDifficulty.setValue(difficulty);
    }

    public LiveData<Integer> getQuestionCount() {
        return questionCount;
    }
    public void setQuestionCount(int count) {
        questionCount.setValue(count);
    }

    public static class ValidationResult {
        public final boolean isValid;
        public final View view;
        public final String errorMessage;
        public ValidationResult(boolean isValid, View view, String errorMessage) {
            this.isValid = isValid;
            this.view = view;
            this.errorMessage = errorMessage;
        }
    }

    public ValidationResult validateConfig(String questionType, String selectedDeck, String questionCountStr, int questionTypePosition) {
        if (questionTypePosition == -1) {
            return new ValidationResult(false, null, "Please select a question type");
        }
        if (selectedDeck == null || selectedDeck.trim().isEmpty()) {
            return new ValidationResult(false, null, "Please select a deck");
        }
        if (questionCountStr == null || questionCountStr.trim().isEmpty()) {
            return new ValidationResult(false, null, "Please enter question count");
        }
        try {
            int questionCount = Integer.parseInt(questionCountStr);
            if (questionCount <= 0 || questionCount > 50) {
                return new ValidationResult(false, null, "Please enter a valid question count (1-50)");
            }
        } catch (NumberFormatException e) {
            return new ValidationResult(false, null, "Please enter a valid question count (1-50)");
        }
        return new ValidationResult(true, null, null);
    }
} 