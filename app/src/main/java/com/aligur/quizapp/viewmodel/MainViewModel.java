package com.aligur.quizapp.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.aligur.quizapp.data.QuizRepository;
import com.aligur.quizapp.data.QuizSession;
import com.aligur.quizapp.data.AppUsage;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.ArrayList;

public class MainViewModel extends ViewModel {
    private final QuizRepository repository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    
    private final MutableLiveData<Integer> totalDecks = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> totalQuestions = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> currentStreak = new MutableLiveData<>(0);
    private final MutableLiveData<String> lastScore = new MutableLiveData<>("No quizzes yet");
    private final MutableLiveData<List<QuizSession>> recentSessions = new MutableLiveData<>();
    private final MutableLiveData<String> greeting = new MutableLiveData<>("Welcome!");
    private final MutableLiveData<String> motivationalQuote = new MutableLiveData<>("Ready to learn?");

    public MainViewModel(QuizRepository repository) {
        this.repository = repository;
        loadDynamicContent();
    }

    public void loadDynamicContent() {
        executor.execute(() -> {
            try {
                // Record app open for streak tracking
                repository.recordAppOpen();
                
                // Load deck and question counts
                int deckCount = repository.getDeckCountSync();
                int questionCount = repository.getQuestionCountSync();
                
                // Load recent quiz sessions
                List<QuizSession> sessions = repository.getRecentQuizSessionsSync(3);
                
                // Calculate current streak (including app opens)
                int streak = calculateCurrentStreak();
                
                // Get last quiz score
                String lastScoreText = getLastQuizScore();
                
                // Update LiveData on main thread
                totalDecks.postValue(deckCount);
                totalQuestions.postValue(questionCount);
                currentStreak.postValue(streak);
                lastScore.postValue(lastScoreText);
                recentSessions.postValue(sessions);
                
                // Update greeting and quote
                greeting.postValue(generateGreeting());
                motivationalQuote.postValue(generateMotivationalQuote());
                
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private int calculateCurrentStreak() {
        try {
            long currentTime = System.currentTimeMillis();
            long oneDay = 24 * 60 * 60 * 1000L;
            
            // Get app usage for the last 30 days
            long thirtyDaysAgo = currentTime - (30 * oneDay);
            List<AppUsage> appUsage = repository.getAppUsageSinceSync(thirtyDaysAgo);
            
            // Get quiz sessions for the last 30 days
            List<QuizSession> sessions = repository.getRecentQuizSessionsSync(30);
            
            // Combine app opens and quiz sessions for streak calculation
            int streak = 0;
            long today = currentTime / oneDay; // Get today's day number
            
            // Check if there's activity today (app open or quiz)
            boolean hasActivityToday = false;
            
            // Check app opens today
            for (AppUsage usage : appUsage) {
                long usageDay = usage.timestamp / oneDay;
                if (usageDay == today) {
                    hasActivityToday = true;
                    break;
                }
            }
            
            // Check quiz sessions today
            for (QuizSession session : sessions) {
                long sessionDay = session.getStartTime() / oneDay;
                if (sessionDay == today) {
                    hasActivityToday = true;
                    break;
                }
            }
            
            if (!hasActivityToday) {
                return 0; // No activity today, streak is broken
            }
            
            // Calculate consecutive days with activity
            long lastActivityDate = -1;
            
            // Process all activities (app opens + quiz sessions) in chronological order
            List<Long> allActivityDays = new ArrayList<>();
            
            // Add app open days
            for (AppUsage usage : appUsage) {
                allActivityDays.add(usage.timestamp / oneDay);
            }
            
            // Add quiz session days
            for (QuizSession session : sessions) {
                allActivityDays.add(session.getStartTime() / oneDay);
            }
            
            // Sort and remove duplicates
            allActivityDays = allActivityDays.stream()
                .distinct()
                .sorted()
                .collect(java.util.stream.Collectors.toList());
            
            // Calculate streak
            for (int i = allActivityDays.size() - 1; i >= 0; i--) {
                long activityDay = allActivityDays.get(i);
                
                if (lastActivityDate == -1) {
                    lastActivityDate = activityDay;
                    streak = 1;
                } else if (activityDay == lastActivityDate - 1) {
                    // Consecutive day
                    streak++;
                    lastActivityDate = activityDay;
                } else if (activityDay < lastActivityDate - 1) {
                    // Gap found, streak is broken
                    break;
                }
            }
            
            return streak;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    private String getLastQuizScore() {
        try {
            List<QuizSession> sessions = repository.getRecentQuizSessionsSync(1);
            if (!sessions.isEmpty()) {
                QuizSession lastSession = sessions.get(0);
                return String.format("%.1f%% (%d/%d)", 
                    lastSession.getSuccessRate(), 
                    lastSession.getCorrectAnswers(), 
                    lastSession.getCorrectAnswers() + lastSession.getWrongAnswers());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "No quizzes yet";
    }

    private String generateGreeting() {
        int hour = java.time.LocalTime.now().getHour();
        if (hour < 12) return "Good morning!";
        else if (hour < 17) return "Good afternoon!";
        else return "Good evening!";
    }

    private String generateMotivationalQuote() {
        String[] quotes = {
            "Knowledge is power!",
            "Every question is a step forward!",
            "Learning never stops!",
            "You're doing great!",
            "Keep pushing forward!"
        };
        return quotes[(int) (Math.random() * quotes.length)];
    }

    // Getters for LiveData
    public LiveData<Integer> getTotalDecks() { return totalDecks; }
    public LiveData<Integer> getTotalQuestions() { return totalQuestions; }
    public LiveData<Integer> getCurrentStreak() { return currentStreak; }
    public LiveData<String> getLastScore() { return lastScore; }
    public LiveData<List<QuizSession>> getRecentSessions() { return recentSessions; }
    public LiveData<String> getGreeting() { return greeting; }
    public LiveData<String> getMotivationalQuote() { return motivationalQuote; }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
} 