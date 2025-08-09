package com.aligur.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.aligur.quizapp.data.AppDatabase;
import com.aligur.quizapp.data.Deck;
import com.aligur.quizapp.data.MultipleChoiceQuestion;
import com.aligur.quizapp.data.QuizRepository;
import com.aligur.quizapp.data.QuizSession;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DeckDetailsActivity extends BaseActivity {
    private TextView tvDeckName, tvDeckDescription;
    private TextView tvTotalQuizzes, tvAvgScore, tvBestScore, tvLastQuiz, tvTotalTime, tvAccuracy;
    private TextView tvEasyCount, tvMediumCount, tvHardCount, tvTotalQuestions;
    private Button btnStartQuiz, btnShowQuestions;
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private long deckId;
    private String deckName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_deck_details);
        applySafePadding();

        // Get deck info from intent
        Intent intent = getIntent();
        deckId = intent.getLongExtra("deck_id", -1);
        deckName = intent.getStringExtra("deck_name");
        String deckDescription = intent.getStringExtra("deck_description");

        Log.d("DeckDetails", "Received deck_id: " + deckId + ", deck_name: " + deckName);

        if (deckId == -1) {
            Log.e("DeckDetails", "Invalid deck_id received: " + deckId);
            Toast.makeText(this, "Error: Invalid deck ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Log.d("DeckDetails", "Starting DeckDetailsActivity with deck: " + deckName + " (ID: " + deckId + ")");

        initViews();
        displayDeckInfo(deckName, deckDescription);
        loadDifficultyBreakdown();
        loadDeckStatistics();
        setupClickListeners();
    }

    private void initViews() {
        // Back button
        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
        
        tvDeckName = findViewById(R.id.tvDeckName);
        tvDeckDescription = findViewById(R.id.tvDeckDescription);
        btnStartQuiz = findViewById(R.id.btnStartQuiz);
        btnShowQuestions = findViewById(R.id.btnShowQuestions);
        
        // Statistics views
        tvTotalQuizzes = findViewById(R.id.tvTotalQuizzes);
        tvAvgScore = findViewById(R.id.tvAvgScore);
        tvBestScore = findViewById(R.id.tvBestScore);
        tvLastQuiz = findViewById(R.id.tvLastQuiz);
        tvTotalTime = findViewById(R.id.tvTotalTime);
        tvAccuracy = findViewById(R.id.tvAccuracy);
        
        // Difficulty breakdown views
        tvEasyCount = findViewById(R.id.tvEasyCount);
        tvMediumCount = findViewById(R.id.tvMediumCount);
        tvHardCount = findViewById(R.id.tvHardCount);
        tvTotalQuestions = findViewById(R.id.tvTotalQuestions);
    }

    private void displayDeckInfo(String name, String description) {
        tvDeckName.setText(name);
        tvDeckDescription.setText(description);
    }



    private void loadDifficultyBreakdown() {
        Log.d("DeckDetails", "Loading difficulty breakdown for deck ID: " + deckId);
        executor.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getDatabaseBuilder(getApplicationContext()).build();
                QuizRepository repo = new QuizRepository(db);
                List<MultipleChoiceQuestion> questions = repo.getQuestionsByDeckSync(deckId);
                
                int easyCount = 0;
                int mediumCount = 0;
                int hardCount = 0;
                int totalQuestions = questions.size();
                
                for (MultipleChoiceQuestion question : questions) {
                    // Determine difficulty based on question text or other criteria
                    // For now, we'll use a simple distribution based on question index
                    // In a real app, you might have a difficulty field in the question
                    int questionIndex = questions.indexOf(question);
                    if (questionIndex < totalQuestions / 3) {
                        easyCount++;
                    } else if (questionIndex < (totalQuestions * 2) / 3) {
                        mediumCount++;
                    } else {
                        hardCount++;
                    }
                }
                
                Log.d("DeckDetails", "Difficulty breakdown - Easy: " + easyCount + ", Medium: " + mediumCount + ", Hard: " + hardCount);
                
                final int finalEasyCount = easyCount;
                final int finalMediumCount = mediumCount;
                final int finalHardCount = hardCount;
                final int finalTotalQuestions = totalQuestions;
                
                runOnUiThread(() -> {
                    tvEasyCount.setText(String.valueOf(finalEasyCount));
                    tvMediumCount.setText(String.valueOf(finalMediumCount));
                    tvHardCount.setText(String.valueOf(finalHardCount));
                    tvTotalQuestions.setText(String.valueOf(finalTotalQuestions));
                });
            } catch (Exception e) {
                Log.e("DeckDetails", "Error loading difficulty breakdown", e);
                e.printStackTrace();
            }
        });
    }

    private void loadDeckStatistics() {
        executor.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getDatabaseBuilder(getApplicationContext()).build();
                QuizRepository repo = new QuizRepository(db);
                List<QuizSession> sessions = repo.getQuizSessionsByDeckSync(deckName);
                
                // Calculate statistics
                int totalQuizzes = sessions.size();
                double totalScore = 0;
                double bestScore = 0;
                long lastQuizTime = 0;
                long totalTime = 0;
                int totalQuestions = 0;
                int totalCorrect = 0;
                
                for (QuizSession session : sessions) {
                    if (session.successRate > 0) {
                        totalScore += session.successRate;
                        if (session.successRate > bestScore) {
                            bestScore = session.successRate;
                        }
                    }
                    
                    if (session.startTime > lastQuizTime) {
                        lastQuizTime = session.startTime;
                    }
                    
                    if (session.endTime > 0 && session.startTime > 0) {
                        totalTime += (session.endTime - session.startTime);
                    }
                    
                    totalQuestions += session.totalQuestions;
                    totalCorrect += session.correctAnswers;
                }
                
                double avgScore = totalQuizzes > 0 ? totalScore / totalQuizzes : 0;
                double accuracy = totalQuestions > 0 ? (double) totalCorrect / totalQuestions * 100 : 0;
                int totalTimeMinutes = (int) (totalTime / (1000 * 60));
                
                // Format last quiz date
                String lastQuizDate = "Never";
                if (lastQuizTime > 0) {
                    SimpleDateFormat sdf = new SimpleDateFormat("MMM dd", Locale.getDefault());
                    lastQuizDate = sdf.format(new Date(lastQuizTime));
                }
                
                final int fTotalQuizzes = totalQuizzes;
                final double fAvgScore = avgScore;
                final double fBestScore = bestScore;
                final String fLastQuizDate = lastQuizDate;
                final int fTotalTimeMinutes = totalTimeMinutes;
                final double fAccuracy = accuracy;
                
                runOnUiThread(() -> {
                    tvTotalQuizzes.setText(String.valueOf(fTotalQuizzes));
                    tvAvgScore.setText(String.format("%.1f%%", fAvgScore));
                    tvBestScore.setText(String.format("%.1f%%", fBestScore));
                    tvLastQuiz.setText(fLastQuizDate);
                    tvTotalTime.setText(String.format("%dm", fTotalTimeMinutes));
                    tvAccuracy.setText(String.format("%.1f%%", fAccuracy));
                });
                
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void setupClickListeners() {
        btnStartQuiz.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Go to quiz config with this deck pre-selected
                Intent intent = new Intent(DeckDetailsActivity.this, QuizConfigActivity.class);
                intent.putExtra("selected_deck", deckName);
                startActivity(intent);
            }
        });
        
        btnShowQuestions.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Go to question list activity
                Intent intent = new Intent(DeckDetailsActivity.this, QuestionListActivity.class);
                intent.putExtra("deck_id", deckId);
                intent.putExtra("deck_name", deckName);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            getWindow().getDecorView().setSystemUiVisibility(
                android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
            );
        }
    }
}