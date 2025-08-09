package com.aligur.quizapp.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.aligur.quizapp.data.QuizRepository;

public class QuizConfigViewModelFactory implements ViewModelProvider.Factory {
    private final QuizRepository repository;

    public QuizConfigViewModelFactory(QuizRepository repository) {
        this.repository = repository;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(QuizConfigViewModel.class)) {
            return (T) new QuizConfigViewModel(repository);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
} 