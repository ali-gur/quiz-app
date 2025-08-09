package com.aligur.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.lifecycle.ViewModelProvider;
import com.aligur.quizapp.data.AppDatabase;
import com.aligur.quizapp.data.Deck;
import com.aligur.quizapp.data.MultipleChoiceQuestion;
import com.aligur.quizapp.data.QuizRepository;
import com.aligur.quizapp.data.QuizSession;
import com.aligur.quizapp.viewmodel.MainViewModel;
import com.aligur.quizapp.viewmodel.ViewModelFactory;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends BaseActivity {
    private MainViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        applySafePadding();

        setupViewModel();
        setupObservers();

        // Bottom Navigation Bar Buttons
        Button btnDecksList = findViewById(R.id.btnDecksList);
        Button btnDecks = findViewById(R.id.btnDecks);
        Button btnStats = findViewById(R.id.btnStats);
        
        // Quick Action Buttons
        Button btnStartQuiz = findViewById(R.id.btnStartQuiz);
        Button btnBrowseDecks = findViewById(R.id.btnBrowseDecks);

        btnDecksList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, DeckListActivity.class);
                startActivity(intent);
            }
        });
        btnDecks.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, FolderListActivity.class);
                startActivity(intent);
            }
        });
        btnStats.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, StatisticsDashboardActivity.class);
                startActivity(intent);
            }
        });

        // Quick Action Button Listeners
        btnStartQuiz.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, QuizConfigActivity.class);
                startActivity(intent);
            }
        });

        btnBrowseDecks.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, DeckListActivity.class);
                startActivity(intent);
            }
        });

    }

    private void setupViewModel() {
        AppDatabase database = AppDatabase.getDatabaseBuilder(this).build();
        QuizRepository repository = new QuizRepository(database);
        ViewModelFactory factory = new ViewModelFactory(repository);
        viewModel = new ViewModelProvider(this, factory).get(MainViewModel.class);
    }

    private void setupObservers() {
        // Observe greeting and quote
        viewModel.getGreeting().observe(this, greeting -> {
            TextView tvGreeting = findViewById(R.id.tvGreeting);
            if (tvGreeting != null) {
                tvGreeting.setText(greeting);
            }
        });

        viewModel.getMotivationalQuote().observe(this, quote -> {
            TextView tvMotivationalQuote = findViewById(R.id.tvMotivationalQuote);
            if (tvMotivationalQuote != null) {
                tvMotivationalQuote.setText(quote);
            }
        });

        // Observe statistics
        viewModel.getTotalDecks().observe(this, deckCount -> {
            TextView tvTotalDecks = findViewById(R.id.tvTotalDecks);
            if (tvTotalDecks != null) {
                tvTotalDecks.setText(String.valueOf(deckCount));
            }
        });

        viewModel.getTotalQuestions().observe(this, questionCount -> {
            TextView tvTotalQuestions = findViewById(R.id.tvTotalQuestions);
            if (tvTotalQuestions != null) {
                tvTotalQuestions.setText(String.valueOf(questionCount));
            }
        });

        viewModel.getCurrentStreak().observe(this, streak -> {
            TextView tvCurrentStreak = findViewById(R.id.tvCurrentStreak);
            if (tvCurrentStreak != null) {
                tvCurrentStreak.setText(String.valueOf(streak));
            }
        });

        viewModel.getLastScore().observe(this, score -> {
            TextView tvLastQuiz = findViewById(R.id.tvLastQuiz);
            if (tvLastQuiz != null) {
                tvLastQuiz.setText(score);
            }
        });

        // Observe recent sessions for activity display
        viewModel.getRecentSessions().observe(this, sessions -> {
            TextView tvRecentActivity = findViewById(R.id.tvRecentActivity);
            if (tvRecentActivity != null) {
                if (sessions == null || sessions.isEmpty()) {
                    tvRecentActivity.setText("No recent activity");
                } else {
                    StringBuilder activityText = new StringBuilder();
                    for (int i = 0; i < Math.min(sessions.size(), 3); i++) {
                        QuizSession session = sessions.get(i);
                        String deckName = session.deckName;
                        String score = String.format("%.0f%%", session.getSuccessRate());
                        activityText.append("• ").append(deckName).append(": ").append(score).append("\n");
                    }
                    tvRecentActivity.setText(activityText.toString().trim());
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh content when returning to the screen
        viewModel.loadDynamicContent();
    }



    private int calculateCurrentStreak(List<QuizSession> sessions) {
        if (sessions.isEmpty()) {
            return 0;
        }
        
        // Sort sessions by start time (most recent first)
        sessions.sort((a, b) -> Long.compare(b.startTime, a.startTime));
        
        int streak = 0;
        long currentDate = System.currentTimeMillis();
        long oneDayInMillis = 24 * 60 * 60 * 1000L;
        
        // Check if there's activity today
        boolean hasActivityToday = false;
        for (QuizSession session : sessions) {
            long sessionDate = session.startTime;
            long daysDiff = (currentDate - sessionDate) / oneDayInMillis;
            
            if (daysDiff == 0) {
                hasActivityToday = true;
                break;
            }
        }
        
        if (!hasActivityToday) {
            return 0; // No activity today, streak is broken
        }
        
        // Calculate consecutive days with activity
        long lastActivityDate = -1;
        for (QuizSession session : sessions) {
            long sessionDate = session.startTime;
            long sessionDay = sessionDate / oneDayInMillis; // Get the day number
            
            if (lastActivityDate == -1) {
                lastActivityDate = sessionDay;
                streak = 1;
            } else if (sessionDay == lastActivityDate - 1) {
                // Consecutive day
                streak++;
                lastActivityDate = sessionDay;
            } else if (sessionDay < lastActivityDate - 1) {
                // Gap found, streak is broken
                break;
            }
        }
        
        return streak;
    }

    private String getLastQuizScore(List<QuizSession> sessions) {
        if (sessions.isEmpty()) {
            return "0%";
        }
        
        // Get the most recent session
        QuizSession lastSession = sessions.get(0);
        return String.format("%.0f%%", lastSession.successRate);
    }

    private void updateCurrentStreak(int streak) {
        TextView tvCurrentStreak = findViewById(R.id.tvCurrentStreak);
        tvCurrentStreak.setText(String.valueOf(streak));
    }

    private void updateLastScore(String score) {
        TextView tvLastQuiz = findViewById(R.id.tvLastQuiz);
        tvLastQuiz.setText(score);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // ViewModel handles background operations now
    }
}