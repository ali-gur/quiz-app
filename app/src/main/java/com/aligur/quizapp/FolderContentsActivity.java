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
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.widget.EditText;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.lifecycle.ViewModelProvider;

import androidx.appcompat.app.AppCompatActivity;

import com.aligur.quizapp.data.AppDatabase;
import com.aligur.quizapp.data.Deck;
import com.aligur.quizapp.data.DeckFolder;
import com.aligur.quizapp.data.Folder;
import com.aligur.quizapp.data.MultipleChoiceQuestion;
import com.aligur.quizapp.data.QuizRepository;
import com.aligur.quizapp.viewmodel.FolderContentsViewModel;
import com.aligur.quizapp.viewmodel.ViewModelFactory;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FolderContentsActivity extends BaseActivity {
    
    private AppDatabase database;
    private ExecutorService executor;
    private ListView listView;
    private LinearLayout emptyStateCard;
    private List<Deck> decks;
    private DeckAdapter adapter;
    private int folderId;
    private String folderName;
    private ActivityResultLauncher<Intent> importLauncher;
    private FolderContentsViewModel viewModel;
    private boolean isDialogShowing = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_folder_contents);
        Log.d("FolderContentsActivity", "*** FOLDER CONTENTS ACTIVITY STARTED ***");
        Toast.makeText(this, "FOLDER CONTENTS ACTIVITY", Toast.LENGTH_LONG).show();
        applySafePadding();
        
        database = AppDatabase.getDatabaseBuilder(this).build();
        executor = Executors.newSingleThreadExecutor();
        
        // Setup ViewModel
        QuizRepository repository = new QuizRepository(database);
        ViewModelFactory factory = new ViewModelFactory(repository);
        viewModel = new ViewModelProvider(this, factory).get(FolderContentsViewModel.class);
        
        // Get folder info from intent
        folderId = getIntent().getIntExtra("folder_id", -1);
        folderName = getIntent().getStringExtra("folder_name");
        
        if (folderId == -1) {
            Toast.makeText(this, "Invalid folder", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        initializeViews();
        setupActivityResultLaunchers();
        setupViewModel();
        loadDecks();
    }
    
    private void initializeViews() {
        // Header
        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
        
        TextView tvTitle = findViewById(R.id.tvTitle);
        tvTitle.setText(folderName);
        
        com.google.android.material.floatingactionbutton.FloatingActionButton btnAddDeck = findViewById(R.id.btnAddDeck);
        btnAddDeck.setOnClickListener(v -> showAddDeckDialog());
        
        // Long press for import deck
        btnAddDeck.setOnLongClickListener(v -> {
            showImportDeckDialog();
            return true;
        });
        
        // List view and empty state
        listView = findViewById(R.id.listView);
        emptyStateCard = findViewById(R.id.emptyStateCard);
        decks = new ArrayList<>();
        adapter = new DeckAdapter();
        listView.setAdapter(adapter);
        
        // Long click for remove from folder
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            Log.d("FolderContents", "Item long clicked at position: " + position);
            showDeckOptionsDialog(decks.get(position));
            return true;
        });
        
        // Click to open deck details
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Log.d("FolderContents", "Item clicked at position: " + position);
            Toast.makeText(this, "Deck clicked at position: " + position, Toast.LENGTH_SHORT).show();
            
            if (position >= 0 && position < decks.size()) {
                Deck deck = decks.get(position);
                Log.d("FolderContents", "Opening deck: " + deck.name + " (ID: " + deck.id + ")");
                openDeckDetails(deck);
            } else {
                Log.e("FolderContents", "Invalid position: " + position + ", decks size: " + decks.size());
                Toast.makeText(this, "Invalid deck position", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void setupActivityResultLaunchers() {
        // Import launcher
        importLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        // Import directly from JSON file
                        importDecksFromFile(uri);
                    }
                }
            }
        );
    }
    
    private void setupViewModel() {
        // Set folder info in ViewModel
        viewModel.setFolderInfo(folderId, folderName);
        
        // Observe decks
        viewModel.getDecks().observe(this, deckList -> {
            decks.clear();
            decks.addAll(deckList);
            adapter.notifyDataSetChanged();
            updateEmptyState();
        });
        
        // Observe loading state
        viewModel.getIsLoading().observe(this, isLoading -> {
            // Could show/hide progress indicator here if needed
        });
        
        // Observe error messages
        viewModel.getErrorMessage().observe(this, errorMessage -> {
            if (errorMessage != null && !errorMessage.isEmpty()) {
                Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
        
        // Observe success messages
        viewModel.getSuccessMessage().observe(this, successMessage -> {
            if (successMessage != null && !successMessage.isEmpty()) {
                Toast.makeText(this, successMessage, Toast.LENGTH_SHORT).show();
            }
        });
        
        // Observe available decks for add dialog
        viewModel.getAvailableDecks().observe(this, availableDecks -> {
            if (availableDecks != null && !availableDecks.isEmpty()) {
                showAddDeckDialogInternal(availableDecks);
            } else if (availableDecks != null && availableDecks.isEmpty()) {
                Toast.makeText(this, "No available decks to add", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void loadDecks() {
        viewModel.loadDecks();
    }
    
    private void updateEmptyState() {
        if (decks.isEmpty()) {
            emptyStateCard.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);
        } else {
            emptyStateCard.setVisibility(View.GONE);
            listView.setVisibility(View.VISIBLE);
        }
    }
    
    private void showAddDeckDialog() {
        if (isDialogShowing) {
            return;
        }
        viewModel.loadAvailableDecks();
    }
    
    private void showAddDeckDialogInternal(List<Deck> availableDecks) {
        if (isDialogShowing) {
            return;
        }
        isDialogShowing = true;
        
        String[] deckNames = new String[availableDecks.size()];
        for (int i = 0; i < availableDecks.size(); i++) {
            deckNames[i] = availableDecks.get(i).name;
        }
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.ModernDialogTheme);
        builder.setTitle("📚 Add Deck to Folder");
        
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_deck_to_folder, null);
        ListView listViewDecks = dialogView.findViewById(R.id.listViewDecks);
        
        // Create adapter for the list
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_list_item_1, deckNames);
        listViewDecks.setAdapter(adapter);
        
        builder.setView(dialogView);
        builder.setNegativeButton("Cancel", (dialog, which) -> {
            isDialogShowing = false;
        });
        
        AlertDialog dialog = builder.create();
        
        // Handle item clicks
        listViewDecks.setOnItemClickListener((parent, view, position, id) -> {
            viewModel.addDeckToFolder(availableDecks.get(position));
            dialog.dismiss();
            isDialogShowing = false;
        });
        
        dialog.setOnDismissListener(dialogInterface -> {
            isDialogShowing = false;
        });
        
        dialog.show();
    }
    
    private void showImportDeckDialog() {
        // Go directly to file selection
        importDeckFromFile();
    }
    

    
    private void importDeckFromFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        
        // Use the same launcher pattern as DeckImportExportActivity
        importLauncher.launch(intent);
    }
    

    
    private void addDeckToFolder(Deck deck) {
        viewModel.addDeckToFolder(deck);
    }
    
    private void showDeckOptionsDialog(Deck deck) {
        String[] options = {"✏️ Rename Deck", "📁 Remove from Folder", "🗑️ Delete Deck"};
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.ModernDialogTheme);
        builder.setTitle("📚 Deck Actions");
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0:
                    showRenameDeckDialog(deck);
                    break;
                case 1:
                    showRemoveDeckDialog(deck);
                    break;
                case 2:
                    showDeleteDeckDialog(deck);
                    break;
            }
        });
        builder.show();
    }
    

    
    private void showRenameDeckDialog(Deck deck) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.ModernDialogTheme);
        builder.setTitle("✏️ Rename Deck");
        
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_folder_edit, null);
        EditText etName = dialogView.findViewById(R.id.etFolderName);
        EditText etDescription = dialogView.findViewById(R.id.etFolderDescription);
        
        etName.setText(deck.name);
        etDescription.setText(deck.description);
        
        builder.setView(dialogView);
        builder.setPositiveButton("Save", null);
        builder.setNegativeButton("Cancel", null);
        
        AlertDialog dialog = builder.create();
        
        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String name = etName.getText().toString().trim();
                String description = etDescription.getText().toString().trim();
                
                if (name.isEmpty()) {
                    etName.setError("Deck name cannot be empty");
                    return;
                }
                
                updateDeck(deck, name, description);
                dialog.dismiss();
            });
        });
        
        dialog.show();
    }
    
    private void updateDeck(Deck deck, String name, String description) {
        viewModel.updateDeck(deck, name, description);
    }
    
    private void showRemoveDeckDialog(Deck deck) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.ModernDialogTheme);
        builder.setTitle("📁 Remove from Folder");
        builder.setMessage("Remove '" + deck.name + "' from this folder?");
        builder.setPositiveButton("Remove", (dialog, which) -> removeDeckFromFolder(deck));
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
    
    private void removeDeckFromFolder(Deck deck) {
        viewModel.removeDeckFromFolder(deck);
    }
    
    private void showDeleteDeckDialog(Deck deck) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.ModernDialogTheme);
        builder.setTitle("🗑️ Delete Deck");
        builder.setMessage("Are you sure you want to delete '" + deck.name + "'?\n\n" +
                         "This will permanently delete the deck and all its questions.");
        builder.setPositiveButton("Delete", (dialog, which) -> deleteDeck(deck));
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
    
    private void deleteDeck(Deck deck) {
        viewModel.deleteDeck(deck);
    }
    
    private void openDeckDetails(Deck deck) {
        Log.d("FolderContents", "openDeckDetails called for deck: " + deck.name + " (ID: " + deck.id + ")");
        Toast.makeText(this, "Opening deck: " + deck.name, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, DeckDetailsActivity.class);
        intent.putExtra("deck_id", deck.id);
        intent.putExtra("deck_name", deck.name);
        Log.d("FolderContents", "Starting DeckDetailsActivity with intent extras - deck_id: " + deck.id + ", deck_name: " + deck.name);
        startActivity(intent);
    }
    
    private class DeckAdapter extends ArrayAdapter<Deck> {
        
        public DeckAdapter() {
            super(FolderContentsActivity.this, 0, decks);
        }
        
        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            Log.d("DeckAdapter", "Creating view for position: " + position);
            
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_deck, parent, false);
                Log.d("DeckAdapter", "Created new view for position: " + position);
            }
            
            Deck deck = getItem(position);
            Log.d("DeckAdapter", "Deck at position " + position + ": " + (deck != null ? deck.name : "null"));
            
            TextView tvName = convertView.findViewById(R.id.tvDeckName);
            TextView tvQuestionCount = convertView.findViewById(R.id.tvQuestionCount);
            
            if (deck != null) {
                tvName.setText(deck.name);
                tvQuestionCount.setText("Loading...");
                
                // Get question count for this deck
                executor.execute(() -> {
                    try {
                        int questionCount = database.multipleChoiceQuestionDao().getQuestionCountByDeck(deck.name);
                        runOnUiThread(() -> {
                            tvQuestionCount.setText(questionCount + " question" + (questionCount != 1 ? "s" : ""));
                        });
                    } catch (Exception e) {
                        Log.e("DeckAdapter", "Error getting question count", e);
                        runOnUiThread(() -> {
                            tvQuestionCount.setText("Error");
                        });
                    }
                });
            }
            
            return convertView;
        }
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

                // Use ViewModel to import the JSON
                runOnUiThread(() -> {
                    viewModel.importDecksFromJson(jsonString.toString());
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(FolderContentsActivity.this, 
                        "Import failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
        }
    }
}