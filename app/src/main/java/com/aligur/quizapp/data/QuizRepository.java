package com.aligur.quizapp.data;

import android.app.Application;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONObject;
import org.json.JSONArray;

public class QuizRepository {
    private final DeckDao deckDao;
    private final MultipleChoiceQuestionDao questionDao;
    private final QuizSessionDao sessionDao;
    private final FolderDao folderDao; // Added FolderDao
    private final AppUsageDao appUsageDao;
    private final DeckFolderDao deckFolderDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public QuizRepository(AppDatabase db) {
        this.deckDao = db.deckDao();
        this.questionDao = db.multipleChoiceQuestionDao();
        this.sessionDao = db.quizSessionDao();
        this.folderDao = db.folderDao(); // Initialize FolderDao
        this.appUsageDao = db.appUsageDao();
        this.deckFolderDao = db.deckFolderDao();
    }

    // --- Deck operations ---
    public LiveData<List<Deck>> getAllDecks() {
        MutableLiveData<List<Deck>> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(deckDao.getAllDecks()));
        return data;
    }

    public List<Deck> getAllDecksSync() {
        return deckDao.getAllDecks();
    }

    public void insertDeck(Deck deck) {
        executor.execute(() -> deckDao.insert(deck));
    }

    public void updateDeck(Deck deck) {
        executor.execute(() -> deckDao.update(deck));
    }
    
    public void updateDeckSync(Deck deck) {
        deckDao.update(deck);
    }

    public void deleteDeck(Deck deck) {
        executor.execute(() -> deckDao.delete(deck));
    }
    
    public void deleteDeckSync(Deck deck) {
        deckDao.delete(deck);
    }

    // --- Question operations ---
    public LiveData<List<MultipleChoiceQuestion>> getAllQuestions() {
        MutableLiveData<List<MultipleChoiceQuestion>> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(questionDao.getAllQuestions()));
        return data;
    }

    public List<MultipleChoiceQuestion> getAllQuestionsSync() {
        return questionDao.getAllQuestions();
    }

    public void updateQuestionSync(MultipleChoiceQuestion question) {
        questionDao.update(question);
    }

    public LiveData<List<MultipleChoiceQuestion>> getQuestionsByDeck(long deckId) {
        MutableLiveData<List<MultipleChoiceQuestion>> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(questionDao.getQuestionsByDeck(deckId)));
        return data;
    }

    public List<MultipleChoiceQuestion> getQuestionsByDeckSync(long deckId) {
        return questionDao.getQuestionsByDeck(deckId);
    }

    public void insertQuestion(MultipleChoiceQuestion question) {
        executor.execute(() -> questionDao.insert(question));
    }

    public void updateQuestion(MultipleChoiceQuestion question) {
        executor.execute(() -> questionDao.update(question));
    }

    public void deleteQuestion(MultipleChoiceQuestion question) {
        executor.execute(() -> questionDao.delete(question));
    }

    // --- Sync methods for TestDataGenerator and validation ---
    public void clearAllDataSync() {
        deckDao.deleteAll();
        questionDao.deleteAll();
    }

    public long insertDeckSync(Deck deck) {
        return deckDao.insert(deck);
    }

    public void insertQuestionSync(MultipleChoiceQuestion question) {
        questionDao.insert(question);
    }

    public Deck getDeckByNameSync(String deckName) {
        return deckDao.getDeckByName(deckName);
    }

    public int getQuestionCountByDeckAndDifficultySync(long deckId, String difficulty) {
        return questionDao.getQuestionCountByDeckAndDifficulty(deckId, difficulty);
    }

    public List<MultipleChoiceQuestion> getRandomQuestionsByDeckAndDifficultySync(long deckId, String difficulty, int count) {
        List<MultipleChoiceQuestion> allQuestions = questionDao.getQuestionsByDeckAndDifficulty(deckId, difficulty);
        if (allQuestions.size() <= count) {
            return allQuestions;
        }
        
        // Shuffle and take the first 'count' questions
        java.util.Collections.shuffle(allQuestions);
        return allQuestions.subList(0, count);
    }

    public int getDeckCountSync() {
        return deckDao.getDeckCount();
    }
    public int getQuestionCountSync() {
        return questionDao.getQuestionCount();
    }

    // --- Quiz Session operations ---
    public void saveQuizSession(QuizSession session) {
        executor.execute(() -> sessionDao.insert(session));
    }

    public LiveData<List<QuizSession>> getAllQuizSessions() {
        MutableLiveData<List<QuizSession>> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(sessionDao.getAllSessions()));
        return data;
    }

    public List<QuizSession> getAllQuizSessionsSync() {
        return sessionDao.getAllSessions();
    }

    // New method for DeckDetailsActivity stats
    public List<QuizSession> getQuizSessionsByDeckSync(String deckName) {
        return sessionDao.getQuizSessionsByDeckSync(deckName);
    }

    public List<QuizSession> getRecentQuizSessionsSync(int limit) {
        return sessionDao.getRecentQuizSessions(limit);
    }

    public int getTotalSessionsSync() {
        return sessionDao.getTotalSessions();
    }

    public double getAverageSuccessRateSync() {
        return sessionDao.getAverageSuccessRate();
    }

    public void clearAllQuizSessions() {
        executor.execute(() -> sessionDao.deleteAll());
    }
    
    // --- Folder operations ---
    public List<Folder> getAllFoldersSync() {
        return folderDao.getAllFolders();
    }
    
    public long insertFolderSync(Folder folder) {
        return folderDao.insertFolder(folder);
    }
    
    public void updateFolderSync(Folder folder) {
        folderDao.updateFolder(folder);
    }
    
    public void deleteFolderSync(Folder folder) {
        folderDao.deleteFolder(folder);
    }
    
    // --- App Usage operations ---
    public void recordAppOpen() {
        executor.execute(() -> {
            AppUsage usage = new AppUsage(System.currentTimeMillis(), "app_open");
            appUsageDao.insert(usage);
        });
    }
    
    public List<AppUsage> getAppUsageSinceSync(long startTime) {
        return appUsageDao.getUsageSince(startTime);
    }
    
    public int getAppUsageCountBetweenSync(long startTime, long endTime) {
        return appUsageDao.getUsageCountBetween(startTime, endTime);
    }
    
    // --- Deck-Folder operations ---
    public List<Deck> getDecksInFolderSync(int folderId) {
        return deckFolderDao.getDecksInFolder(folderId);
    }
    
    public boolean isDeckInFolderSync(long deckId, int folderId) {
        return deckFolderDao.isDeckInFolder(deckId, folderId);
    }
    
    public void insertDeckFolderSync(DeckFolder deckFolder) {
        deckFolderDao.insertDeckFolder(deckFolder);
    }
    
    public void removeDeckFromFolderSync(long deckId, int folderId) {
        deckFolderDao.removeDeckFromFolder(deckId, folderId);
    }
    
    public void importDecksFromJsonSync(String jsonString, int folderId) throws Exception {
        // Parse JSON and import decks
        JSONObject importData = new JSONObject(jsonString);
        JSONArray decksArray = importData.getJSONArray("decks");
        
        for (int i = 0; i < decksArray.length(); i++) {
            JSONObject deckJson = decksArray.getJSONObject(i);
            
            // Create deck
            Deck deck = new Deck(
                deckJson.getString("name"),
                deckJson.getString("description")
            );
            long deckId = insertDeckSync(deck);
            
            // Add deck to folder
            DeckFolder deckFolder = new DeckFolder(deckId, folderId);
            deckFolderDao.insertDeckFolder(deckFolder);
            
            // Import questions for this deck
            JSONArray questionsArray = deckJson.getJSONArray("questions");
            for (int j = 0; j < questionsArray.length(); j++) {
                JSONObject questionJson = questionsArray.getJSONObject(j);
                
                JSONArray optionsArray = questionJson.getJSONArray("options");
                String[] options = new String[optionsArray.length()];
                for (int k = 0; k < optionsArray.length(); k++) {
                    options[k] = optionsArray.getString(k);
                }
                
                MultipleChoiceQuestion question = new MultipleChoiceQuestion(
                    questionJson.getString("questionText"),
                    questionJson.getString("correctAnswer"),
                    options,
                    deckId,
                    questionJson.getString("difficulty")
                );
                
                // Restore statistics
                question.timesSeen = questionJson.getInt("timesSeen");
                question.timesCorrect = questionJson.getInt("timesCorrect");
                question.timesWrong = questionJson.getInt("timesWrong");
                question.positiveStreak = questionJson.getInt("positiveStreak");
                question.negativeStreak = questionJson.getInt("negativeStreak");
                question.lastAnsweredAt = questionJson.getLong("lastAnsweredAt");
                
                insertQuestionSync(question);
            }
        }
    }
} 