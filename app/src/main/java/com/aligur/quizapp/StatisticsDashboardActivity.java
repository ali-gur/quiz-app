package com.aligur.quizapp;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.Button;
import android.widget.ImageView;
import android.view.View;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.aligur.quizapp.data.AppDatabase;
import com.aligur.quizapp.data.QuizSession;
import com.aligur.quizapp.data.MultipleChoiceQuestion;
import com.aligur.quizapp.data.Deck;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import java.util.Calendar;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

public class StatisticsDashboardActivity extends BaseActivity {
    
    private AppDatabase database;
    private ExecutorService executor;
    private Timer updateTimer;
    
    // Overall Statistics UI Components
    private TextView tvOverallTotalQuizzes;
    private TextView tvOverallAvgScore;
    private TextView tvOverallPerfectQuizzes;
    private TextView tvOverallTotalQuestions;
    private TextView tvOverallCorrect;
    private TextView tvOverallIncorrect;
    private TextView tvOverallAccuracy;
    private TextView tvOverallTotalTime;
    
    // Daily Statistics UI Components
    private TextView tvDailyTotalQuizzes;
    private TextView tvDailyAvgScore;
    private TextView tvDailyPerfectQuizzes;
    private TextView tvDailyTotalQuestions;
    private TextView tvDailyCorrect;
    private TextView tvDailyIncorrect;
    private TextView tvDailyAccuracy;
    private TextView tvDailyTotalTime;
    
    // Weekly Statistics UI Components
    private TextView tvWeeklyTotalQuizzes;
    private TextView tvWeeklyAvgScore;
    private TextView tvWeeklyPerfectQuizzes;
    private TextView tvWeeklyTotalQuestions;
    private TextView tvWeeklyCorrect;
    private TextView tvWeeklyIncorrect;
    private TextView tvWeeklyAccuracy;
    private TextView tvWeeklyTotalTime;
    
    // Monthly Statistics UI Components
    private TextView tvMonthlyTotalQuizzes;
    private TextView tvMonthlyAvgScore;
    private TextView tvMonthlyPerfectQuizzes;
    private TextView tvMonthlyTotalQuestions;
    private TextView tvMonthlyCorrect;
    private TextView tvMonthlyIncorrect;
    private TextView tvMonthlyAccuracy;
    private TextView tvMonthlyTotalTime;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics_dashboard);
        applySafePadding();
        
        // Initialize components
        database = AppDatabase.getDatabaseBuilder(this).build();
        executor = Executors.newSingleThreadExecutor();
        
        initializeViews();
        loadStatistics();
        
        // Start automatic updates every 30 seconds
        startAutoUpdate();
    }
    
    private void initializeViews() {
        // Initialize Overall Statistics views
        tvOverallTotalQuizzes = findViewById(R.id.tvOverallTotalQuizzes);
        tvOverallAvgScore = findViewById(R.id.tvOverallAvgScore);
        tvOverallPerfectQuizzes = findViewById(R.id.tvOverallPerfectQuizzes);
        tvOverallTotalQuestions = findViewById(R.id.tvOverallTotalQuestions);
        tvOverallCorrect = findViewById(R.id.tvOverallCorrect);
        tvOverallIncorrect = findViewById(R.id.tvOverallIncorrect);
        tvOverallAccuracy = findViewById(R.id.tvOverallAccuracy);
        tvOverallTotalTime = findViewById(R.id.tvOverallTotalTime);
        
        // Initialize Daily Statistics views
        tvDailyTotalQuizzes = findViewById(R.id.tvDailyTotalQuizzes);
        tvDailyAvgScore = findViewById(R.id.tvDailyAvgScore);
        tvDailyPerfectQuizzes = findViewById(R.id.tvDailyPerfectQuizzes);
        tvDailyTotalQuestions = findViewById(R.id.tvDailyTotalQuestions);
        tvDailyCorrect = findViewById(R.id.tvDailyCorrect);
        tvDailyIncorrect = findViewById(R.id.tvDailyIncorrect);
        tvDailyAccuracy = findViewById(R.id.tvDailyAccuracy);
        tvDailyTotalTime = findViewById(R.id.tvDailyTotalTime);
        
        // Initialize Weekly Statistics views
        tvWeeklyTotalQuizzes = findViewById(R.id.tvWeeklyTotalQuizzes);
        tvWeeklyAvgScore = findViewById(R.id.tvWeeklyAvgScore);
        tvWeeklyPerfectQuizzes = findViewById(R.id.tvWeeklyPerfectQuizzes);
        tvWeeklyTotalQuestions = findViewById(R.id.tvWeeklyTotalQuestions);
        tvWeeklyCorrect = findViewById(R.id.tvWeeklyCorrect);
        tvWeeklyIncorrect = findViewById(R.id.tvWeeklyIncorrect);
        tvWeeklyAccuracy = findViewById(R.id.tvWeeklyAccuracy);
        tvWeeklyTotalTime = findViewById(R.id.tvWeeklyTotalTime);
        
        // Initialize Monthly Statistics views
        tvMonthlyTotalQuizzes = findViewById(R.id.tvMonthlyTotalQuizzes);
        tvMonthlyAvgScore = findViewById(R.id.tvMonthlyAvgScore);
        tvMonthlyPerfectQuizzes = findViewById(R.id.tvMonthlyPerfectQuizzes);
        tvMonthlyTotalQuestions = findViewById(R.id.tvMonthlyTotalQuestions);
        tvMonthlyCorrect = findViewById(R.id.tvMonthlyCorrect);
        tvMonthlyIncorrect = findViewById(R.id.tvMonthlyIncorrect);
        tvMonthlyAccuracy = findViewById(R.id.tvMonthlyAccuracy);
        tvMonthlyTotalTime = findViewById(R.id.tvMonthlyTotalTime);
        
        // Back button
        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }
    
    private void loadStatistics() {
        executor.execute(() -> {
            try {
                // Load quiz sessions
                List<QuizSession> quizSessions = database.quizSessionDao().getAllSessions();
                
                // Calculate statistics for different time periods
                StatisticsData overallStats = calculateStatistics(quizSessions);
                StatisticsData dailyStats = calculateDailyStatistics(quizSessions);
                StatisticsData weeklyStats = calculateWeeklyStatistics(quizSessions);
                StatisticsData monthlyStats = calculateMonthlyStatistics(quizSessions);
                
                // Update UI on main thread
                runOnUiThread(() -> {
                    updateOverallStatistics(overallStats);
                    updateDailyStatistics(dailyStats);
                    updateWeeklyStatistics(weeklyStats);
                    updateMonthlyStatistics(monthlyStats);
                });
                
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error loading statistics: " + e.getMessage(), 
                                 Toast.LENGTH_SHORT).show();
                });
            }
        });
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
    
    private void stopAutoUpdate() {
        if (updateTimer != null) {
            updateTimer.cancel();
            updateTimer = null;
        }
    }
    
    private StatisticsData calculateStatistics(List<QuizSession> sessions) {
        int totalQuizzes = sessions.size();
        double totalScore = 0;
        int perfectQuizzes = 0;
        int totalQuestions = 0;
        int totalCorrect = 0;
        long totalTime = 0;
        
        for (QuizSession session : sessions) {
            if (session.successRate > 0) {
                totalScore += session.successRate;
                if (session.successRate == 100.0) {
                    perfectQuizzes++;
                }
            }
            
            totalQuestions += session.totalQuestions;
            totalCorrect += session.correctAnswers;
            
            if (session.endTime > 0 && session.startTime > 0) {
                totalTime += (session.endTime - session.startTime);
            }
        }
        
        double avgScore = totalQuizzes > 0 ? totalScore / totalQuizzes : 0;
        double accuracy = totalQuestions > 0 ? (double) totalCorrect / totalQuestions * 100 : 0;
        int totalTimeMinutes = (int) (totalTime / (1000 * 60));
        
        return new StatisticsData(totalQuizzes, avgScore, perfectQuizzes, totalQuestions, 
                                totalCorrect, totalQuestions - totalCorrect, accuracy, totalTimeMinutes);
    }
    
    private StatisticsData calculateDailyStatistics(List<QuizSession> sessions) {
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);
        long todayStart = today.getTimeInMillis();
        
        List<QuizSession> dailySessions = sessions.stream()
                .filter(session -> session.startTime >= todayStart)
                .collect(Collectors.toList());
        
        return calculateStatistics(dailySessions);
    }
    
    private StatisticsData calculateWeeklyStatistics(List<QuizSession> sessions) {
        Calendar weekStart = Calendar.getInstance();
        weekStart.set(Calendar.DAY_OF_WEEK, weekStart.getFirstDayOfWeek());
        weekStart.set(Calendar.HOUR_OF_DAY, 0);
        weekStart.set(Calendar.MINUTE, 0);
        weekStart.set(Calendar.SECOND, 0);
        weekStart.set(Calendar.MILLISECOND, 0);
        long weekStartTime = weekStart.getTimeInMillis();
        
        List<QuizSession> weeklySessions = sessions.stream()
                .filter(session -> session.startTime >= weekStartTime)
                .collect(Collectors.toList());
        
        return calculateStatistics(weeklySessions);
    }
    
    private StatisticsData calculateMonthlyStatistics(List<QuizSession> sessions) {
        Calendar monthStart = Calendar.getInstance();
        monthStart.set(Calendar.DAY_OF_MONTH, 1);
        monthStart.set(Calendar.HOUR_OF_DAY, 0);
        monthStart.set(Calendar.MINUTE, 0);
        monthStart.set(Calendar.SECOND, 0);
        monthStart.set(Calendar.MILLISECOND, 0);
        long monthStartTime = monthStart.getTimeInMillis();
        
        List<QuizSession> monthlySessions = sessions.stream()
                .filter(session -> session.startTime >= monthStartTime)
                .collect(Collectors.toList());
        
        return calculateStatistics(monthlySessions);
    }
    
    private void updateOverallStatistics(StatisticsData stats) {
        tvOverallTotalQuizzes.setText(String.valueOf(stats.totalQuizzes));
        tvOverallAvgScore.setText(String.format("%.1f%%", stats.avgScore));
        tvOverallPerfectQuizzes.setText(String.valueOf(stats.perfectQuizzes));
        tvOverallTotalQuestions.setText(String.valueOf(stats.totalQuestions));
        tvOverallCorrect.setText(String.valueOf(stats.correctAnswers));
        tvOverallIncorrect.setText(String.valueOf(stats.incorrectAnswers));
        tvOverallAccuracy.setText(String.format("%.1f%%", stats.accuracy));
        tvOverallTotalTime.setText(String.format("%dm", stats.totalTimeMinutes));
    }
    
    private void updateDailyStatistics(StatisticsData stats) {
        tvDailyTotalQuizzes.setText(String.valueOf(stats.totalQuizzes));
        tvDailyAvgScore.setText(String.format("%.1f%%", stats.avgScore));
        tvDailyPerfectQuizzes.setText(String.valueOf(stats.perfectQuizzes));
        tvDailyTotalQuestions.setText(String.valueOf(stats.totalQuestions));
        tvDailyCorrect.setText(String.valueOf(stats.correctAnswers));
        tvDailyIncorrect.setText(String.valueOf(stats.incorrectAnswers));
        tvDailyAccuracy.setText(String.format("%.1f%%", stats.accuracy));
        tvDailyTotalTime.setText(String.format("%dm", stats.totalTimeMinutes));
    }
    
    private void updateWeeklyStatistics(StatisticsData stats) {
        tvWeeklyTotalQuizzes.setText(String.valueOf(stats.totalQuizzes));
        tvWeeklyAvgScore.setText(String.format("%.1f%%", stats.avgScore));
        tvWeeklyPerfectQuizzes.setText(String.valueOf(stats.perfectQuizzes));
        tvWeeklyTotalQuestions.setText(String.valueOf(stats.totalQuestions));
        tvWeeklyCorrect.setText(String.valueOf(stats.correctAnswers));
        tvWeeklyIncorrect.setText(String.valueOf(stats.incorrectAnswers));
        tvWeeklyAccuracy.setText(String.format("%.1f%%", stats.accuracy));
        tvWeeklyTotalTime.setText(String.format("%dm", stats.totalTimeMinutes));
    }
    
    private void updateMonthlyStatistics(StatisticsData stats) {
        tvMonthlyTotalQuizzes.setText(String.valueOf(stats.totalQuizzes));
        tvMonthlyAvgScore.setText(String.format("%.1f%%", stats.avgScore));
        tvMonthlyPerfectQuizzes.setText(String.valueOf(stats.perfectQuizzes));
        tvMonthlyTotalQuestions.setText(String.valueOf(stats.totalQuestions));
        tvMonthlyCorrect.setText(String.valueOf(stats.correctAnswers));
        tvMonthlyIncorrect.setText(String.valueOf(stats.incorrectAnswers));
        tvMonthlyAccuracy.setText(String.format("%.1f%%", stats.accuracy));
        tvMonthlyTotalTime.setText(String.format("%dm", stats.totalTimeMinutes));
    }
    
    private static class StatisticsData {
        int totalQuizzes;
        double avgScore;
        int perfectQuizzes;
        int totalQuestions;
        int correctAnswers;
        int incorrectAnswers;
        double accuracy;
        int totalTimeMinutes;
        
        StatisticsData(int totalQuizzes, double avgScore, int perfectQuizzes, 
                      int totalQuestions, int correctAnswers, int incorrectAnswers, 
                      double accuracy, int totalTimeMinutes) {
            this.totalQuizzes = totalQuizzes;
            this.avgScore = avgScore;
            this.perfectQuizzes = perfectQuizzes;
            this.totalQuestions = totalQuestions;
            this.correctAnswers = correctAnswers;
            this.incorrectAnswers = incorrectAnswers;
            this.accuracy = accuracy;
            this.totalTimeMinutes = totalTimeMinutes;
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopAutoUpdate();
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
        }
    }
}