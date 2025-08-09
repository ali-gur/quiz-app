package com.aligur.quizapp.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.aligur.quizapp.data.QuizRepository;
import com.aligur.quizapp.data.QuizSession;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.Timer;
import java.util.TimerTask;

public class StatisticsViewModel extends ViewModel {
    private final QuizRepository repository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private Timer updateTimer;
    
    private final MutableLiveData<Integer> totalQuizzes = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> totalQuestions = new MutableLiveData<>(0);
    private final MutableLiveData<Double> averageScore = new MutableLiveData<>(0.0);
    private final MutableLiveData<Integer> totalDecks = new MutableLiveData<>(0);
    private final MutableLiveData<Double> accuracy = new MutableLiveData<>(0.0);
    private final MutableLiveData<Integer> currentStreak = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> bestStreak = new MutableLiveData<>(0);
    private final MutableLiveData<Long> totalTime = new MutableLiveData<>(0L);
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public StatisticsViewModel(QuizRepository repository) {
        this.repository = repository;
        loadStatistics();
        startAutoUpdate();
    }

    public void loadStatistics() {
        isLoading.setValue(true);
        
        executor.execute(() -> {
            try {
                // Load basic counts
                int deckCount = repository.getDeckCountSync();
                int questionCount = repository.getQuestionCountSync();
                
                // Load quiz sessions for statistics
                List<QuizSession> allSessions = repository.getAllQuizSessionsSync();
                
                // Calculate statistics
                int totalQuizzesCount = allSessions.size();
                double avgScore = calculateAverageScore(allSessions);
                double accuracyRate = calculateAccuracy(allSessions);
                int currentStreakValue = calculateCurrentStreak(allSessions);
                int bestStreakValue = calculateBestStreak(allSessions);
                long totalTimeValue = calculateTotalTime(allSessions);
                
                // Update LiveData on main thread
                totalDecks.postValue(deckCount);
                totalQuestions.postValue(questionCount);
                totalQuizzes.postValue(totalQuizzesCount);
                averageScore.postValue(avgScore);
                accuracy.postValue(accuracyRate);
                currentStreak.postValue(currentStreakValue);
                bestStreak.postValue(bestStreakValue);
                totalTime.postValue(totalTimeValue);
                
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                isLoading.postValue(false);
            }
        });
    }

    private double calculateAverageScore(List<QuizSession> sessions) {
        if (sessions.isEmpty()) return 0.0;
        
        double totalScore = 0.0;
        for (QuizSession session : sessions) {
            totalScore += session.getSuccessRate();
        }
        return totalScore / sessions.size();
    }

    private double calculateAccuracy(List<QuizSession> sessions) {
        if (sessions.isEmpty()) return 0.0;
        
        int totalCorrect = 0;
        int totalQuestions = 0;
        for (QuizSession session : sessions) {
            totalCorrect += session.getCorrectAnswers();
            totalQuestions += session.getCorrectAnswers() + session.getWrongAnswers();
        }
        
        return totalQuestions > 0 ? (double) totalCorrect / totalQuestions * 100 : 0.0;
    }

    private int calculateCurrentStreak(List<QuizSession> sessions) {
        if (sessions.isEmpty()) return 0;
        
        int streak = 0;
        long currentTime = System.currentTimeMillis();
        long oneDay = 24 * 60 * 60 * 1000L;
        
        for (QuizSession session : sessions) {
            if (session.getSuccessRate() >= 70.0) { // Consider 70%+ as successful
                long daysSince = (currentTime - session.getStartTime()) / oneDay;
                if (daysSince <= 1) {
                    streak++;
                } else {
                    break;
                }
            } else {
                break;
            }
        }
        return streak;
    }

    private int calculateBestStreak(List<QuizSession> sessions) {
        if (sessions.isEmpty()) return 0;
        
        int bestStreak = 0;
        int currentStreak = 0;
        
        for (QuizSession session : sessions) {
            if (session.getSuccessRate() >= 70.0) {
                currentStreak++;
                bestStreak = Math.max(bestStreak, currentStreak);
            } else {
                currentStreak = 0;
            }
        }
        return bestStreak;
    }

    private long calculateTotalTime(List<QuizSession> sessions) {
        long totalTime = 0;
        for (QuizSession session : sessions) {
            totalTime += session.getQuizDuration();
        }
        return totalTime;
    }

    private void startAutoUpdate() {
        updateTimer = new Timer();
        updateTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                loadStatistics();
            }
        }, 30000, 30000); // Update every 30 seconds
    }

    // Getters for LiveData
    public LiveData<Integer> getTotalQuizzes() { return totalQuizzes; }
    public LiveData<Integer> getTotalQuestions() { return totalQuestions; }
    public LiveData<Double> getAverageScore() { return averageScore; }
    public LiveData<Integer> getTotalDecks() { return totalDecks; }
    public LiveData<Double> getAccuracy() { return accuracy; }
    public LiveData<Integer> getCurrentStreak() { return currentStreak; }
    public LiveData<Integer> getBestStreak() { return bestStreak; }
    public LiveData<Long> getTotalTime() { return totalTime; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (updateTimer != null) {
            updateTimer.cancel();
            updateTimer = null;
        }
        executor.shutdown();
    }
} 