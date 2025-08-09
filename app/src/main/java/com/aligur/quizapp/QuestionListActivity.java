package com.aligur.quizapp;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.aligur.quizapp.data.AppDatabase;
import com.aligur.quizapp.data.MultipleChoiceQuestion;
import com.aligur.quizapp.data.QuizRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class QuestionListActivity extends BaseActivity {
    
    private AppDatabase database;
    private ExecutorService executor;
    private ListView listView;
    private List<MultipleChoiceQuestion> questions;
    private QuestionListAdapter adapter;
    private long deckId;
    private String deckName;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_question_list);
        applySafePadding();
        
        // Get deck info from intent
        deckId = getIntent().getLongExtra("deck_id", -1);
        deckName = getIntent().getStringExtra("deck_name");
        
        Log.d("QuestionList", "Received deck_id: " + deckId + ", deck_name: " + deckName);
        
        if (deckId == -1) {
            Log.e("QuestionList", "Invalid deck_id received: " + deckId);
            Toast.makeText(this, "Error: Invalid deck ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Initialize database and executor
        database = AppDatabase.getDatabaseBuilder(this).build();
        executor = Executors.newSingleThreadExecutor();
        
        initializeViews();
        loadQuestions();
    }
    
    private void initializeViews() {
        // Back button
        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
        
        // Title
        TextView tvTitle = findViewById(R.id.tvTitle);
        tvTitle.setText(deckName);
        
        // List
        listView = findViewById(R.id.listView);
        questions = new ArrayList<>();
        adapter = new QuestionListAdapter();
        listView.setAdapter(adapter);
    }
    
    private void loadQuestions() {
        executor.execute(() -> {
            try {
                Log.d("QuestionList", "Loading questions for deck ID: " + deckId);
                
                QuizRepository repo = new QuizRepository(database);
                List<MultipleChoiceQuestion> loadedQuestions = repo.getQuestionsByDeckSync(deckId);
                
                Log.d("QuestionList", "Found " + loadedQuestions.size() + " questions");
                
                runOnUiThread(() -> {
                    questions.clear();
                    questions.addAll(loadedQuestions);
                    adapter.notifyDataSetChanged();
                    
                    if (questions.isEmpty()) {
                        Toast.makeText(QuestionListActivity.this, "No questions found in this deck", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                Log.e("QuestionList", "Error loading questions", e);
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(QuestionListActivity.this, "Error loading questions: " + e.getMessage(), 
                                 Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
    
    private class QuestionListAdapter extends ArrayAdapter<MultipleChoiceQuestion> {
        
        public QuestionListAdapter() {
            super(QuestionListActivity.this, 0, questions);
        }
        
        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_question_list, parent, false);
            }
            
            MultipleChoiceQuestion question = getItem(position);
            
            TextView tvQuestionText = convertView.findViewById(R.id.tvQuestionText);
            TextView tvQuestionNumber = convertView.findViewById(R.id.tvQuestionNumber);
            TextView tvOptions = convertView.findViewById(R.id.tvOptions);
            TextView tvCorrectAnswer = convertView.findViewById(R.id.tvCorrectAnswer);
            
            if (question != null) {
                tvQuestionNumber.setText("#" + (position + 1));
                tvQuestionText.setText(question.questionText);
                
                // Show options
                StringBuilder optionsText = new StringBuilder();
                if (question.options != null && question.options.length > 0) {
                    for (int i = 0; i < question.options.length; i++) {
                        optionsText.append((char)('A' + i)).append(") ").append(question.options[i]);
                        if (i < question.options.length - 1) {
                            optionsText.append("\n");
                        }
                    }
                }
                tvOptions.setText(optionsText.toString());
                
                // Show correct answer
                if (question.correctAnswer != null && !question.correctAnswer.isEmpty()) {
                    tvCorrectAnswer.setText("✓ " + question.correctAnswer);
                } else {
                    tvCorrectAnswer.setText("✓ No correct answer set");
                }
            }
            
            return convertView;
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
        }
    }
} 