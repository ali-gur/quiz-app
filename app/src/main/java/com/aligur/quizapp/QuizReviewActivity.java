package com.aligur.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.aligur.quizapp.data.QuizState;
import com.aligur.quizapp.data.MultipleChoiceQuestion;
import java.util.List;

public class QuizReviewActivity extends BaseActivity {
    private TextView tvQuestionProgress, tvQuestionText;
    private Button btnOption1, btnOption2, btnOption3, btnOption4;
    private Button btnPrevious, btnNext, btnHome;
    private QuizState quizState;
    private List<MultipleChoiceQuestion> answeredQuestions;
    private List<Integer> userSelectedOptions;
    private int currentQuestionIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_review);
        applySafePadding();

        // Get quiz state from intent
        quizState = (QuizState) getIntent().getSerializableExtra("quiz_state");
        if (quizState == null) {
            finish();
            return;
        }

        initViews();
        setupData();
        setupClickListeners();
        setupBackPressHandler();
        displayCurrentQuestion();
    }

    private void initViews() {
        tvQuestionProgress = findViewById(R.id.tvQuestionProgress);
        tvQuestionText = findViewById(R.id.tvQuestionText);
        btnOption1 = findViewById(R.id.btnOption1);
        btnOption2 = findViewById(R.id.btnOption2);
        btnOption3 = findViewById(R.id.btnOption3);
        btnOption4 = findViewById(R.id.btnOption4);
        btnPrevious = findViewById(R.id.btnPrevious);
        btnNext = findViewById(R.id.btnNext);
        btnHome = findViewById(R.id.btnHome);
    }

    private void setupData() {
        answeredQuestions = quizState.getSelectedQuestions();
        userSelectedOptions = quizState.getUserSelectedOptions();
    }

    private void setupClickListeners() {
        btnPrevious.setOnClickListener(v -> {
            if (currentQuestionIndex > 0) {
                currentQuestionIndex--;
                displayCurrentQuestion();
            }
        });

        btnNext.setOnClickListener(v -> {
            if (currentQuestionIndex < answeredQuestions.size() - 1) {
                currentQuestionIndex++;
                displayCurrentQuestion();
            }
        });

        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void setupBackPressHandler() {
        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });
    }

    private void displayCurrentQuestion() {
        if (currentQuestionIndex >= answeredQuestions.size()) return;

        MultipleChoiceQuestion question = answeredQuestions.get(currentQuestionIndex);
        int userSelectedOption = userSelectedOptions.get(currentQuestionIndex);

        // Update progress
        tvQuestionProgress.setText(String.format("Question %d of %d", currentQuestionIndex + 1, answeredQuestions.size()));

        // Set question text
        tvQuestionText.setText(question.questionText);

        // Set options
        btnOption1.setText("A. " + question.options[0]);
        btnOption2.setText("B. " + question.options[1]);
        btnOption3.setText("C. " + question.options[2]);
        btnOption4.setText("D. " + question.options[3]);

        // Find correct answer
        int correctOptionIndex = -1;
        for (int i = 0; i < question.options.length; i++) {
            if (question.options[i].equals(question.correctAnswer)) {
                correctOptionIndex = i;
                break;
            }
        }

        // Reset all buttons to normal state
        resetButtonColors();

        // Highlight correct answer in green
        if (correctOptionIndex >= 0) {
            getButtonByIndex(correctOptionIndex).setBackground(getResources().getDrawable(R.drawable.answer_button_correct, null));
        }

        // Highlight user's wrong answer in red (if different from correct)
        if (userSelectedOption != correctOptionIndex && userSelectedOption >= 0 && userSelectedOption < 4) {
            getButtonByIndex(userSelectedOption).setBackground(getResources().getDrawable(R.drawable.answer_button_incorrect, null));
        }

        // Update navigation buttons
        updateNavigationButtons();
    }

    private void resetButtonColors() {
        btnOption1.setBackground(getResources().getDrawable(R.drawable.answer_button_disabled, null));
        btnOption2.setBackground(getResources().getDrawable(R.drawable.answer_button_disabled, null));
        btnOption3.setBackground(getResources().getDrawable(R.drawable.answer_button_disabled, null));
        btnOption4.setBackground(getResources().getDrawable(R.drawable.answer_button_disabled, null));
    }

    private Button getButtonByIndex(int index) {
        switch (index) {
            case 0: return btnOption1;
            case 1: return btnOption2;
            case 2: return btnOption3;
            case 3: return btnOption4;
            default: return btnOption1;
        }
    }

    private void updateNavigationButtons() {
        // Update button states based on current question
        boolean canGoPrevious = currentQuestionIndex > 0;
        boolean canGoNext = currentQuestionIndex < answeredQuestions.size() - 1;
        
        // Keep buttons enabled but use alpha for visual feedback
        btnPrevious.setEnabled(true);
        btnNext.setEnabled(true);
        
        // Update button alpha for visual feedback (keep same size)
        btnPrevious.setAlpha(canGoPrevious ? 1.0f : 0.5f);
        btnNext.setAlpha(canGoNext ? 1.0f : 0.5f);
    }
} 