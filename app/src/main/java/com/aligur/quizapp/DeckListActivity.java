package com.aligur.quizapp;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.aligur.quizapp.data.AppDatabase;
import com.aligur.quizapp.data.Deck;
import com.aligur.quizapp.data.MultipleChoiceQuestion;
import com.aligur.quizapp.data.QuizRepository;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DeckListActivity extends BaseActivity {
    private AppDatabase database;
    private ExecutorService executor;
    private ListView listView;
    private List<Deck> decks;
    private DeckListAdapter adapter;
    private ActivityResultLauncher<Intent> importLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_deck_list);
        applySafePadding();

        // Initialize database and executor
        database = AppDatabase.getDatabaseBuilder(this).build();
        executor = Executors.newSingleThreadExecutor();

        setupActivityResultLaunchers();
        initializeViews();
        loadDecks();
    }

    private void setupActivityResultLaunchers() {
        // Import launcher
        importLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        importDecksFromFile(uri);
                    }
                }
            }
        );
    }

    private void initializeViews() {
        listView = findViewById(R.id.listViewDecks);
        
        // Set up back button
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        
        // Set up import button
        findViewById(R.id.btnImportDeck).setOnClickListener(v -> {
            showImportDeckDialog();
        });
    }

    private void loadDecks() {
        executor.execute(() -> {
            try {
                QuizRepository repo = new QuizRepository(database);
                decks = repo.getAllDecksSync();
                
                runOnUiThread(() -> {
                    if (decks.isEmpty()) {
                        // Show empty state
                        findViewById(R.id.tvEmptyState).setVisibility(View.VISIBLE);
                        listView.setVisibility(View.GONE);
                    } else {
                        // Show deck list
                        findViewById(R.id.tvEmptyState).setVisibility(View.GONE);
                        listView.setVisibility(View.VISIBLE);
                        
                        adapter = new DeckListAdapter();
                        listView.setAdapter(adapter);
                        
                        // Set up click listener
                        listView.setOnItemClickListener((parent, view, position, id) -> {
                            Deck deck = decks.get(position);
                            openDeckDetails(deck);
                        });
                    }
                });
            } catch (Exception e) {
                Log.e("DeckList", "Error loading decks", e);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error loading decks: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void openDeckDetails(Deck deck) {
        Intent intent = new Intent(this, DeckDetailsActivity.class);
        intent.putExtra("deck_id", deck.id);
        intent.putExtra("deck_name", deck.name);
        intent.putExtra("deck_description", deck.description);
        startActivity(intent);
    }

    private void showImportDeckDialog() {
        // Go directly to file selection
        importDeckFromFile();
    }

    private void importDeckFromFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        importLauncher.launch(intent);
    }

    private void importDecksFromFile(Uri uri) {
        executor.execute(() -> {
            try {
                // Read JSON file
                StringBuilder jsonString = new StringBuilder();
                try (InputStream inputStream = getContentResolver().openInputStream(uri);
                     BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        jsonString.append(line);
                    }
                }

                JSONObject importData = new JSONObject(jsonString.toString());
                JSONArray decksArray = importData.getJSONArray("decks");

                QuizRepository repo = new QuizRepository(database);

                final int[] importedDecks = {0};
                final int[] importedQuestions = {0};

                for (int i = 0; i < decksArray.length(); i++) {
                    JSONObject deckJson = decksArray.getJSONObject(i);
                    
                    // Create deck
                    Deck deck = new Deck(
                        deckJson.getString("name"),
                        deckJson.getString("description")
                    );
                    long deckId = repo.insertDeckSync(deck);
                    importedDecks[0]++;

                    // Import questions for this deck
                    JSONArray questionsArray = deckJson.getJSONArray("questions");
                    for (int j = 0; j < questionsArray.length(); j++) {
                        JSONObject questionJson = questionsArray.getJSONObject(j);
                        
                        JSONArray optionsArray = questionJson.getJSONArray("options");
                        String[] options = new String[optionsArray.length()];
                        for (int k = 0; k < optionsArray.length(); k++) {
                            options[k] = optionsArray.getString(k);
                        }

                        MultipleChoiceQuestion question = new MultipleChoiceQuestion(
                            questionJson.getString("questionText"),
                            questionJson.getString("correctAnswer"),
                            options,
                            deckId,
                            questionJson.getString("difficulty")
                        );

                        // Restore statistics
                        question.timesSeen = questionJson.getInt("timesSeen");
                        question.timesCorrect = questionJson.getInt("timesCorrect");
                        question.timesWrong = questionJson.getInt("timesWrong");
                        question.positiveStreak = questionJson.getInt("positiveStreak");
                        question.negativeStreak = questionJson.getInt("negativeStreak");
                        question.lastAnsweredAt = questionJson.getLong("lastAnsweredAt");

                        repo.insertQuestionSync(question);
                        importedQuestions[0]++;
                    }
                }

                runOnUiThread(() -> {
                    Toast.makeText(DeckListActivity.this, 
                        "Imported " + importedDecks[0] + " decks with " + importedQuestions[0] + " questions", 
                        Toast.LENGTH_LONG).show();
                    loadDecks(); // Refresh the list
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(DeckListActivity.this, 
                        "Import failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private class DeckListAdapter extends ArrayAdapter<Deck> {
        public DeckListAdapter() {
            super(DeckListActivity.this, 0, decks);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_deck_list, parent, false);
            }

            Deck deck = getItem(position);

            TextView tvDeckName = convertView.findViewById(R.id.tvDeckName);
            TextView tvDeckDescription = convertView.findViewById(R.id.tvDeckDescription);
            TextView tvQuestionCount = convertView.findViewById(R.id.tvQuestionCount);

            tvDeckName.setText(deck.name);
            tvDeckDescription.setText(deck.description);
            
            // Load question count for this deck
            executor.execute(() -> {
                try {
                    QuizRepository repo = new QuizRepository(database);
                    int questionCount = repo.getQuestionsByDeckSync(deck.id).size();
                    
                    runOnUiThread(() -> {
                        tvQuestionCount.setText(questionCount + " questions");
                    });
                } catch (Exception e) {
                    Log.e("DeckList", "Error loading question count for deck: " + deck.name, e);
                }
            });

            return convertView;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
} 