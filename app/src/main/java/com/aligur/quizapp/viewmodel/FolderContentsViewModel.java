package com.aligur.quizapp.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.aligur.quizapp.data.QuizRepository;
import com.aligur.quizapp.data.Deck;
import com.aligur.quizapp.data.DeckFolder;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FolderContentsViewModel extends ViewModel {
    private final QuizRepository repository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    
    private final MutableLiveData<List<Deck>> decks = new MutableLiveData<>();
    private final MutableLiveData<List<Deck>> availableDecks = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<String> successMessage = new MutableLiveData<>();
    
    private int folderId;
    private String folderName;
    
    public FolderContentsViewModel(QuizRepository repository) {
        this.repository = repository;
    }
    
    public void setFolderInfo(int folderId, String folderName) {
        this.folderId = folderId;
        this.folderName = folderName;
        loadDecks();
    }
    
    public void loadDecks() {
        isLoading.postValue(true);
        executor.execute(() -> {
            try {
                List<Deck> folderDecks = repository.getDecksInFolderSync(folderId);
                decks.postValue(folderDecks);
                isLoading.postValue(false);
            } catch (Exception e) {
                e.printStackTrace();
                errorMessage.postValue("Error loading decks: " + e.getMessage());
                isLoading.postValue(false);
            }
        });
    }
    
    public void loadAvailableDecks() {
        executor.execute(() -> {
            try {
                List<Deck> allDecks = repository.getAllDecksSync();
                List<Deck> available = new java.util.ArrayList<>();
                
                for (Deck deck : allDecks) {
                    if (!repository.isDeckInFolderSync(deck.id, folderId)) {
                        available.add(deck);
                    }
                }
                
                availableDecks.postValue(available);
            } catch (Exception e) {
                e.printStackTrace();
                errorMessage.postValue("Error loading available decks: " + e.getMessage());
            }
        });
    }
    
    public void addDeckToFolder(Deck deck) {
        executor.execute(() -> {
            try {
                DeckFolder deckFolder = new DeckFolder(deck.id, folderId);
                repository.insertDeckFolderSync(deckFolder);
                successMessage.postValue("Deck added to folder");
                loadDecks(); // Refresh the list
            } catch (Exception e) {
                e.printStackTrace();
                errorMessage.postValue("Error adding deck to folder: " + e.getMessage());
            }
        });
    }
    
    public void removeDeckFromFolder(Deck deck) {
        executor.execute(() -> {
            try {
                repository.removeDeckFromFolderSync(deck.id, folderId);
                successMessage.postValue("Deck removed from folder");
                loadDecks(); // Refresh the list
            } catch (Exception e) {
                e.printStackTrace();
                errorMessage.postValue("Error removing deck from folder: " + e.getMessage());
            }
        });
    }
    
    public void updateDeck(Deck deck, String name, String description) {
        executor.execute(() -> {
            try {
                deck.name = name;
                deck.description = description;
                deck.updatedAt = System.currentTimeMillis();
                repository.updateDeckSync(deck);
                successMessage.postValue("Deck updated successfully");
                
                // Update the local list immediately for live updates
                List<Deck> currentDecks = decks.getValue();
                if (currentDecks != null) {
                    for (int i = 0; i < currentDecks.size(); i++) {
                        if (currentDecks.get(i).id == deck.id) {
                            currentDecks.get(i).name = name;
                            currentDecks.get(i).description = description;
                            currentDecks.get(i).updatedAt = deck.updatedAt;
                            decks.postValue(currentDecks);
                            break;
                        }
                    }
                }
                
                // Also refresh from database to ensure consistency
                loadDecks();
            } catch (Exception e) {
                e.printStackTrace();
                errorMessage.postValue("Error updating deck: " + e.getMessage());
            }
        });
    }
    
    public void deleteDeck(Deck deck) {
        executor.execute(() -> {
            try {
                // First remove from folder if it's in this folder
                repository.removeDeckFromFolderSync(deck.id, folderId);
                
                // Then delete the deck itself
                repository.deleteDeckSync(deck);
                
                successMessage.postValue("Deck deleted successfully");
                loadDecks(); // Refresh the list
            } catch (Exception e) {
                e.printStackTrace();
                errorMessage.postValue("Error deleting deck: " + e.getMessage());
            }
        });
    }
    
    public void importDecksFromJson(String jsonString) {
        executor.execute(() -> {
            try {
                // This will be implemented in the repository
                repository.importDecksFromJsonSync(jsonString, folderId);
                successMessage.postValue("Decks imported successfully");
                loadDecks(); // Refresh the list
            } catch (Exception e) {
                e.printStackTrace();
                errorMessage.postValue("Import failed: " + e.getMessage());
            }
        });
    }
    
    // Getters for LiveData
    public LiveData<List<Deck>> getDecks() { return decks; }
    public LiveData<List<Deck>> getAvailableDecks() { return availableDecks; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<String> getSuccessMessage() { return successMessage; }
    
    public int getFolderId() { return folderId; }
    public String getFolderName() { return folderName; }
    
    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
} 