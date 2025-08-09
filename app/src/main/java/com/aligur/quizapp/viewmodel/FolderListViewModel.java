package com.aligur.quizapp.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.aligur.quizapp.data.Folder;
import com.aligur.quizapp.data.QuizRepository;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FolderListViewModel extends ViewModel {
    private final QuizRepository repository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    
    private final MutableLiveData<List<Folder>> folders = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public FolderListViewModel(QuizRepository repository) {
        this.repository = repository;
        loadFolders();
    }

    public void loadFolders() {
        isLoading.setValue(true);
        errorMessage.setValue(null);
        
        executor.execute(() -> {
            try {
                List<Folder> folderList = repository.getAllFoldersSync();
                folders.postValue(folderList);
            } catch (Exception e) {
                errorMessage.postValue("Error loading folders: " + e.getMessage());
            } finally {
                isLoading.postValue(false);
            }
        });
    }

    public void addFolder(String name, String description) {
        executor.execute(() -> {
            try {
                Folder folder = new Folder(name, description);
                long folderId = repository.insertFolderSync(folder);
                if (folderId > 0) {
                    loadFolders(); // Refresh the list
                } else {
                    errorMessage.postValue("Failed to create folder");
                }
            } catch (Exception e) {
                errorMessage.postValue("Error creating folder: " + e.getMessage());
            }
        });
    }

    public void updateFolder(Folder folder) {
        executor.execute(() -> {
            try {
                repository.updateFolderSync(folder);
                loadFolders(); // Refresh the list
            } catch (Exception e) {
                errorMessage.postValue("Error updating folder: " + e.getMessage());
            }
        });
    }

    public void deleteFolder(Folder folder) {
        executor.execute(() -> {
            try {
                repository.deleteFolderSync(folder);
                loadFolders(); // Refresh the list
            } catch (Exception e) {
                errorMessage.postValue("Error deleting folder: " + e.getMessage());
            }
        });
    }

    // Getters for LiveData
    public LiveData<List<Folder>> getFolders() { return folders; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
} 