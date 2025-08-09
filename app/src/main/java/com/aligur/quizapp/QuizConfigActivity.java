package com.aligur.quizapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.aligur.quizapp.data.AppDatabase;
import com.aligur.quizapp.data.QuizRepository;
import com.aligur.quizapp.data.QuizState;

import com.aligur.quizapp.viewmodel.QuizConfigViewModel;
import com.aligur.quizapp.viewmodel.QuizConfigViewModelFactory;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.view.View;

public class QuizConfigActivity extends BaseActivity {
    
    private TextView btnEasy, btnMedium, btnHard;
    private Button btnStartQuiz;
    private ImageView btnBack;
    private EditText editTextQuestionCount;
    
    private int selectedDifficulty = 1; // 0=Easy, 1=Medium, 2=Hard
    
    private QuizConfigViewModel viewModel;
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_config);
        applySafePadding();
        
        // Check if a deck is pre-selected via Intent
        Intent intent = getIntent();
        String preselectedDeck = intent.getStringExtra("selected_deck");
        boolean isDeckPreselected = preselectedDeck != null && !preselectedDeck.isEmpty();
        
        // Setup database and ViewModel
        setupDatabase();
        
        initViews();
        setupClickListeners();
        
        // Hide deck/type selection if deck is preselected
        if (isDeckPreselected) {
            // spinnerQuestionType.setVisibility(android.view.View.GONE); // Removed
            // autoCompleteDecks.setVisibility(android.view.View.GONE); // Removed
        }
        // If deck is preselected, set it in the ViewModel
        if (isDeckPreselected) {
            executor.execute(() -> {
                AppDatabase db = AppDatabase.getDatabaseBuilder(getApplicationContext()).build();
                QuizRepository repo = new QuizRepository(db);
                com.aligur.quizapp.data.Deck deck = repo.getDeckByNameSync(preselectedDeck);
                if (deck != null) {
                    runOnUiThread(() -> viewModel.setSelectedDeck(deck));
                }
            });
        }
        // Removed: populateTestData();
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

    private void setupDatabase() {
        AppDatabase db = AppDatabase.getDatabaseBuilder(getApplicationContext()).build();
        QuizRepository repo = new QuizRepository(db);
        QuizConfigViewModelFactory factory = new QuizConfigViewModelFactory(repo);
        viewModel = new ViewModelProvider(this, factory).get(QuizConfigViewModel.class);
        
        // Observe decks for autocomplete
        viewModel.getDecks().observe(this, decks -> {
            updateDeckAutocomplete(decks);
        });
    }
    
    private void initViews() {
        btnEasy = findViewById(R.id.btnEasy);
        btnMedium = findViewById(R.id.btnMedium);
        btnHard = findViewById(R.id.btnHard);
        btnStartQuiz = findViewById(R.id.btnStartQuiz);
        btnBack = findViewById(R.id.btnBack);

        editTextQuestionCount = findViewById(R.id.editTextQuestionCount);
        
        // Set default question count
        editTextQuestionCount.setText("5");
    }
    
    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> onBackPressed());
        btnEasy.setOnClickListener(v -> selectDifficulty(0));
        btnMedium.setOnClickListener(v -> selectDifficulty(1));
        btnHard.setOnClickListener(v -> selectDifficulty(2));
        btnStartQuiz.setOnClickListener(v -> startQuiz());
    }
    

    

    
    private void updateDeckAutocomplete(List<com.aligur.quizapp.data.Deck> decks) {
        // No-op: deck selection removed from UI
    }
    
    private void selectDifficulty(int difficulty) {
        selectedDifficulty = difficulty;
        updateDifficultyButtons();
        
        // Update ViewModel
        switch (difficulty) {
            case 0: viewModel.setSelectedDifficulty("easy"); break;
            case 1: viewModel.setSelectedDifficulty("medium"); break;
            case 2: viewModel.setSelectedDifficulty("hard"); break;
        }
    }
    
    private void updateDifficultyButtons() {
        // Reset all buttons
        btnEasy.setBackgroundResource(R.drawable.difficulty_button_left);
        btnMedium.setBackgroundResource(R.drawable.difficulty_button_center);
        btnHard.setBackgroundResource(R.drawable.difficulty_button_right);
        btnEasy.setTextColor(getColor(R.color.text_hint));
        btnMedium.setTextColor(getColor(R.color.text_hint));
        btnHard.setTextColor(getColor(R.color.text_hint));
        btnEasy.setSelected(false);
        btnMedium.setSelected(false);
        btnHard.setSelected(false);
        
        // Set selected button
        switch (selectedDifficulty) {
            case 0:
                btnEasy.setSelected(true);
                btnEasy.setTextColor(Color.WHITE);
                break;
            case 1:
                btnMedium.setBackgroundResource(R.drawable.difficulty_button_center);
                btnMedium.setTextColor(Color.WHITE);
                break;
            case 2:
                btnHard.setSelected(true);
                btnHard.setTextColor(Color.WHITE);
                break;
        }
    }

    private void startQuiz() {
        // Clear previous errors
        clearValidationErrors();
        
        // Get selected values
        Intent intent = getIntent();
        String preselectedDeck = intent.getStringExtra("selected_deck");
        String questionType = "Çoktan Seçmeli"; // Only one type for now
        String selectedDeck = preselectedDeck;
        String questionCountStr = editTextQuestionCount.getText().toString().trim();
        
        // Centralized validation
        QuizConfigViewModel.ValidationResult validationResult = viewModel.validateConfig(
            questionType, selectedDeck, questionCountStr, 0
        );
        if (!validationResult.isValid) {
            showValidationError(validationResult.view, validationResult.errorMessage);
            return;
        }
        // Check if question type is implemented
        if (!questionType.equals("Çoktan Seçmeli")) {
            android.widget.Toast.makeText(this, 
                String.format(getString(R.string.question_type_not_implemented), questionType), 
                android.widget.Toast.LENGTH_LONG).show();
            return; // Don't proceed with quiz
        }
        int questionCount = Integer.parseInt(questionCountStr);
        String difficulty = getDifficultyString(selectedDifficulty);
        // Log config before starting quiz
        android.util.Log.d("QuizConfig", "Starting quiz with config: type=" + questionType + ", deck=" + selectedDeck + ", difficulty=" + difficulty + ", count=" + questionCount);
        
        // Select random questions before starting quiz
        executor.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getDatabaseBuilder(getApplicationContext()).build();
                QuizRepository repo = new QuizRepository(db);
                com.aligur.quizapp.data.Deck deck = repo.getDeckByNameSync(selectedDeck);
                if (deck != null) {
                    int availableQuestions = repo.getQuestionCountByDeckAndDifficultySync(deck.id, difficulty);
                    if (availableQuestions < questionCount) {
                        runOnUiThread(() -> {
                            showValidationError(editTextQuestionCount, 
                                String.format("Only %d questions available for selected criteria", availableQuestions));
                        });
                    } else {
                        // Select random questions
                        List<com.aligur.quizapp.data.MultipleChoiceQuestion> selectedQuestions = 
                            repo.getRandomQuestionsByDeckAndDifficultySync(deck.id, difficulty, questionCount);
                        
                        android.util.Log.d("QuizConfig", "Selected " + selectedQuestions.size() + " random questions");
                        
                        // Create QuizState with selected questions
                        QuizState quizState = new QuizState(questionType, selectedDeck, selectedDifficulty, questionCount);
                        quizState.setSelectedQuestions(selectedQuestions);
                        
                        runOnUiThread(() -> {
                            startQuizWithQuizState(quizState);
                        });
                    }
                } else {
                    runOnUiThread(() -> {
                        showValidationError(editTextQuestionCount, getString(R.string.error_deck_not_found));
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    showValidationError(editTextQuestionCount, getString(R.string.error_no_questions_available));
                });
            }
        });
    }
    
    private void clearValidationErrors() {
        editTextQuestionCount.setError(null);
    }
    
    private void showValidationError(android.view.View view, String errorMessage) {
        if (view instanceof EditText) {
            ((EditText) view).setError(errorMessage);
        } else {
            // For other view types, show a toast
            android.widget.Toast.makeText(this, errorMessage, android.widget.Toast.LENGTH_SHORT).show();
        }
    }
    
    private boolean isDeckValid(String deckName) {
        // Check if deck exists in the current deck list
        List<com.aligur.quizapp.data.Deck> decks = viewModel.getDecks().getValue();
        if (decks != null) {
            for (com.aligur.quizapp.data.Deck deck : decks) {
                if (deck.name.equalsIgnoreCase(deckName.trim())) {
                    return true;
                }
            }
        }
        android.util.Log.d("QuizConfig", "Deck validation failed for: '" + deckName + "'");
        android.util.Log.d("QuizConfig", "Available decks: " + (decks != null ? decks.toString() : "null"));
        return false;
    }
    
    private String getDifficultyString(int difficulty) {
        switch (difficulty) {
            case 0: return "easy";
            case 1: return "medium";
            case 2: return "hard";
            default: return "medium";
        }
    }
    
    private void startQuizWithQuizState(QuizState quizState) {
        Intent intent = new Intent(this, QuizActivity.class);
        intent.putExtra("quiz_state", quizState);
        startActivity(intent);
        finish(); // Close config activity so back doesn't return to it
    }
}
