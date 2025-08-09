package com.aligur.quizapp.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.aligur.quizapp.data.QuizRepository;

public class ViewModelFactory implements ViewModelProvider.Factory {
    private final QuizRepository repository;

    public ViewModelFactory(QuizRepository repository) {
        this.repository = repository;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(MainViewModel.class)) {
            return (T) new MainViewModel(repository);
        } else if (modelClass.isAssignableFrom(FolderListViewModel.class)) {
            return (T) new FolderListViewModel(repository);
        } else if (modelClass.isAssignableFrom(StatisticsViewModel.class)) {
            return (T) new StatisticsViewModel(repository);
        } else if (modelClass.isAssignableFrom(QuizConfigViewModel.class)) {
            return (T) new QuizConfigViewModel(repository);
        } else if (modelClass.isAssignableFrom(FolderContentsViewModel.class)) {
            return (T) new FolderContentsViewModel(repository);
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
} 