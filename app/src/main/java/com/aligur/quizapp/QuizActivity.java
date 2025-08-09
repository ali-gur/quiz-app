package com.aligur.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.aligur.quizapp.data.QuizState;
import com.aligur.quizapp.data.MultipleChoiceQuestion;
import com.aligur.quizapp.data.AppDatabase;
import com.aligur.quizapp.data.QuizRepository;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class QuizActivity extends BaseActivity {
    private TextView tvDeckTitle, tvQuestionProgress, tvQuestion;
    private ProgressBar progressBar;
    private Button btnAnswer1, btnAnswer2, btnAnswer3, btnAnswer4;
    private Button btnNextQuestion;

    private QuizState quizState;
    private int selectedAnswer = -1;
    private ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_question);
        applySafePadding();

        // Get QuizState from intent
        quizState = (QuizState) getIntent().getSerializableExtra("quiz_state");
        if (quizState == null) {
            // Handle error - no quiz state provided
            finish();
            return;
        }

        initViews();
        setupQuestion();
        setupClickListeners();
    }

    private void initViews() {
        tvDeckTitle = findViewById(R.id.tvDeckTitle);
        tvQuestionProgress = findViewById(R.id.tvQuestionProgress);
        tvQuestion = findViewById(R.id.tvQuestion);
        progressBar = findViewById(R.id.progressBar);

        btnAnswer1 = findViewById(R.id.btnAnswer1);
        btnAnswer2 = findViewById(R.id.btnAnswer2);
        btnAnswer3 = findViewById(R.id.btnAnswer3);
        btnAnswer4 = findViewById(R.id.btnAnswer4);

        btnNextQuestion = findViewById(R.id.btnNextQuestion);
    }

    private void setupQuestion() {
        MultipleChoiceQuestion currentQuestion = quizState.getCurrentQuestion();
        if (currentQuestion == null) {
            // No more questions, finish quiz
            finishQuiz();
            return;
        }

        tvDeckTitle.setText(quizState.getSelectedDeck());
        tvQuestionProgress.setText(String.format("Soru %d / %d",
                quizState.getCurrentQuestionIndex() + 1, quizState.getSelectedQuestions().size()));

        int progress = (int) ((float) (quizState.getCurrentQuestionIndex() + 1) / quizState.getSelectedQuestions().size() * 100);
        progressBar.setProgress(progress);

        tvQuestion.setText(currentQuestion.questionText);

        // Set answer options
        btnAnswer1.setText(currentQuestion.options[0]);
        btnAnswer2.setText(currentQuestion.options[1]);
        btnAnswer3.setText(currentQuestion.options[2]);
        btnAnswer4.setText(currentQuestion.options[3]);

        // Reset button states - use simple gray background
        btnAnswer1.setBackgroundResource(R.drawable.answer_button_normal);
        btnAnswer2.setBackgroundResource(R.drawable.answer_button_normal);
        btnAnswer3.setBackgroundResource(R.drawable.answer_button_normal);
        btnAnswer4.setBackgroundResource(R.drawable.answer_button_normal);
        btnAnswer1.setEnabled(true);
        btnAnswer2.setEnabled(true);
        btnAnswer3.setEnabled(true);
        btnAnswer4.setEnabled(true);

        // Hide next button initially
        btnNextQuestion.setVisibility(View.GONE);
        selectedAnswer = -1;
    }

    private void setupClickListeners() {
        Button[] answerButtons = {btnAnswer1, btnAnswer2, btnAnswer3, btnAnswer4};

        for (int i = 0; i < answerButtons.length; i++) {
            final int answerIndex = i;
            answerButtons[i].setOnClickListener(v -> selectAnswer(answerIndex));
        }

        btnNextQuestion.setOnClickListener(v -> nextQuestion());
    }

    private void selectAnswer(int answerIndex) {
        if (selectedAnswer != -1) {
            android.util.Log.d("QuizActivity", "Answer already selected: " + selectedAnswer);
            return; // Already answered
        }

        android.util.Log.d("QuizActivity", "Selecting answer: " + answerIndex);
        selectedAnswer = answerIndex;
        Button[] answerButtons = {btnAnswer1, btnAnswer2, btnAnswer3, btnAnswer4};
        MultipleChoiceQuestion currentQuestion = quizState.getCurrentQuestion();

        // Find correct answer index
        int correctAnswerIndex = -1;
        for (int i = 0; i < currentQuestion.options.length; i++) {
            if (currentQuestion.options[i].equals(currentQuestion.correctAnswer)) {
                correctAnswerIndex = i;
                break;
            }
        }

        android.util.Log.d("QuizActivity", "Correct answer index: " + correctAnswerIndex);
        android.util.Log.d("QuizActivity", "Selected answer index: " + selectedAnswer);

        // Set button backgrounds based on correct/incorrect
        for (int i = 0; i < answerButtons.length; i++) {
            if (i == correctAnswerIndex) {
                // Always show correct answer in green
                answerButtons[i].setBackground(getResources().getDrawable(R.drawable.answer_button_correct, null));
                android.util.Log.d("QuizActivity", "Button " + i + " set to correct (green)");
            } else if (i == selectedAnswer && i != correctAnswerIndex) {
                // Show selected wrong answer in red
                answerButtons[i].setBackground(getResources().getDrawable(R.drawable.answer_button_incorrect, null));
                android.util.Log.d("QuizActivity", "Button " + i + " set to incorrect (red)");
            } else {
                // Other buttons remain normal gray
                answerButtons[i].setBackground(getResources().getDrawable(R.drawable.answer_button_disabled, null));
                android.util.Log.d("QuizActivity", "Button " + i + " set to normal (gray)");
            }
        }

        // Record the answer
        boolean isCorrect = (selectedAnswer == correctAnswerIndex);
        quizState.recordAnswer(selectedAnswer, isCorrect);
        android.util.Log.d("QuizActivity", "Answer recorded: " + (isCorrect ? "correct" : "incorrect"));

        // Update question statistics in database
        updateQuestionStatistics(currentQuestion, isCorrect);

        // Show next button and update text based on whether this is the last question
        btnNextQuestion.setVisibility(View.VISIBLE);
        updateNextButtonText();
    }

    private void updateQuestionStatistics(MultipleChoiceQuestion question, boolean isCorrect) {
        executor.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getDatabaseBuilder(getApplicationContext()).build();
                QuizRepository repo = new QuizRepository(db);
                
                // Update the question statistics
                question.timesSeen++;
                if (isCorrect) {
                    question.timesCorrect++;
                    question.positiveStreak++;
                    question.negativeStreak = 0;
                } else {
                    question.timesWrong++;
                    question.negativeStreak++;
                    question.positiveStreak = 0;
                }
                question.lastAnsweredAt = System.currentTimeMillis();
                
                // Save updated question to database
                repo.updateQuestionSync(question);
                
                android.util.Log.d("QuizActivity", "Question " + question.id + " updated: seen=" + 
                    question.timesSeen + ", correct=" + question.timesCorrect + ", positiveStreak=" + question.positiveStreak);
                
            } catch (Exception e) {
                android.util.Log.e("QuizActivity", "Error updating question statistics", e);
            }
        });
    }

    private void updateNextButtonText() {
        // Check if this will be the last question after advancing
        quizState.nextQuestion(); // Temporarily advance to check
        boolean hasMoreAfterNext = quizState.hasMoreQuestions();
        quizState.setCurrentQuestionIndex(quizState.getCurrentQuestionIndex() - 1); // Restore position
        
        if (hasMoreAfterNext) {
            btnNextQuestion.setText(R.string.next_question);
        } else {
            btnNextQuestion.setText(R.string.finish_quiz);
        }
    }

    private void nextQuestion() {
        quizState.nextQuestion();
        
        if (quizState.hasMoreQuestions()) {
            // Load next question
            setupQuestion();
        } else {
            // Finish quiz
            finishQuiz();
        }
    }

    private void finishQuiz() {
        Intent intent = new Intent(this, QuizResultsActivity.class);
        intent.putExtra("quiz_state", quizState);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}