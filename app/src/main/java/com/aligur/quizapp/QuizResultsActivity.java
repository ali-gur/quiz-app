package com.aligur.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import com.aligur.quizapp.data.QuizState;
import com.aligur.quizapp.data.QuizSession;
import com.aligur.quizapp.data.AppDatabase;
import com.aligur.quizapp.data.QuizRepository;
import androidx.room.Room;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class QuizResultsActivity extends BaseActivity {
    private TextView tvQuestionCount, tvCorrectAnswers, tvWrongAnswers;
    private TextView tvSuccessRate, tvDeckName;
    private Button btnReviewQuestions, btnBackToDeck, btnHome;

    private QuizState quizState;
    private ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_results);
        applySafePadding();

        // Get results from intent
        getResultsFromIntent();

        initViews();
        displayResults();
        setupClickListeners();
        setupBackPressHandler();
        
        // Save quiz session data
        saveQuizSessionData();
    }

    private void getResultsFromIntent() {
        Intent intent = getIntent();
        if (intent != null) {
            quizState = (QuizState) intent.getSerializableExtra("quiz_state");
            if (quizState == null) {
                // Handle error - no quiz state provided
                finish();
                return;
            }
        }
    }

    private void initViews() {
        tvQuestionCount = findViewById(R.id.tvQuestionCount);
        tvCorrectAnswers = findViewById(R.id.tvCorrectAnswers);
        tvWrongAnswers = findViewById(R.id.tvWrongAnswers);
        tvSuccessRate = findViewById(R.id.tvSuccessRate);
        tvDeckName = findViewById(R.id.tvDeckName);

        btnReviewQuestions = findViewById(R.id.btnReviewQuestions);
        btnBackToDeck = findViewById(R.id.btnBackToDeck);
        btnHome = findViewById(R.id.btnHome);
    }

    private void displayResults() {
        if (quizState == null) return;

        tvQuestionCount.setText(String.valueOf(quizState.getQuestionCount()));
        tvCorrectAnswers.setText(String.valueOf(quizState.getCorrectAnswers()));
        tvWrongAnswers.setText(String.valueOf(quizState.getWrongAnswers()));
        
        double successRate = quizState.getSuccessRate();
        tvSuccessRate.setText(String.format("%.0f%%", successRate));
        
        // Set dynamic color for success rate
        int successColor;
        if (successRate >= 80) {
            successColor = getColor(R.color.success_high); // Green for high success
        } else if (successRate >= 60) {
            successColor = getColor(R.color.success_medium); // Yellow for medium success
        } else {
            successColor = getColor(R.color.success_low); // Red for low success
        }
        tvSuccessRate.setTextColor(successColor);
        
        tvDeckName.setText(quizState.getSelectedDeck());
    }

    private void setupClickListeners() {
        btnReviewQuestions.setOnClickListener(v -> reviewQuestions());
        btnBackToDeck.setOnClickListener(v -> goBackToDeck());
        btnHome.setOnClickListener(v -> goHome());
    }

    private void reviewQuestions() {
        // Navigate to quiz review screen
        Intent intent = new Intent(this, QuizReviewActivity.class);
        intent.putExtra("quiz_state", quizState);
        startActivity(intent);
    }

    private void goBackToDeck() {
        // Navigate back to deck details
        Intent intent = new Intent(this, DeckDetailsActivity.class);
        intent.putExtra("deck_name", quizState.getSelectedDeck());
        // You might need to pass deck_id and deck_description if available
        // For now, we'll just pass the deck name and let DeckDetailsActivity handle it
        startActivity(intent);
        finish();
    }

    private void goHome() {
        // Navigate to main screen
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void setupBackPressHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Prevent going back to quiz questions
                goHome();
            }
        });
    }

    private void saveQuizSessionData() {
        if (quizState == null) return;
        
        executor.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getDatabaseBuilder(getApplicationContext()).build();
                QuizRepository repo = new QuizRepository(db);
                
                // Create quiz session data
                QuizSession session = new QuizSession(
                    quizState.getSelectedDeck(),
                    quizState.getQuestionType(),
                    getDifficultyString(quizState.getDifficulty()),
                    quizState.getQuestionCount(),
                    quizState.getCorrectAnswers(),
                    quizState.getWrongAnswers(),
                    quizState.getSuccessRate(),
                    quizState.getQuizDuration(),
                    quizState.getStartTime(),
                    System.currentTimeMillis()
                );
                
                // Save to database
                repo.saveQuizSession(session);
                
                android.util.Log.d("QuizResults", "Quiz session saved: " + session.deckName + 
                    " - " + session.correctAnswers + "/" + session.totalQuestions + 
                    " (" + String.format("%.1f", session.successRate) + "%)");
                
            } catch (Exception e) {
                android.util.Log.e("QuizResults", "Error saving quiz session", e);
            }
        });
    }
    
    private String getDifficultyString(int difficulty) {
        switch (difficulty) {
            case 0: return "easy";
            case 1: return "medium";
            case 2: return "hard";
            default: return "medium";
        }
    }
} 