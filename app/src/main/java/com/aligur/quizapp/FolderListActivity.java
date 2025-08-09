package com.aligur.quizapp;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.aligur.quizapp.data.AppDatabase;
import com.aligur.quizapp.data.Folder;
import com.aligur.quizapp.data.FolderDao;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FolderListActivity extends BaseActivity {
    
    private AppDatabase database;
    private ExecutorService executor;
    private ListView listView;
    private List<Folder> folders;
    private FolderAdapter adapter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_folder_list);
        applySafePadding();
        
        // Initialize database and executor
        database = AppDatabase.getDatabaseBuilder(this).build();
        executor = Executors.newSingleThreadExecutor();
        
        // Test database accessibility
        testDatabaseAccess();
        
        initializeViews();
        loadFolders();
    }
    
    private void testDatabaseAccess() {
        executor.execute(() -> {
            try {
                // Simple test to see if database is accessible
                int folderCount = database.folderDao().getFolderCount();
                Log.d("FolderList", "Database test successful, folder count: " + folderCount);
            } catch (Exception e) {
                Log.e("FolderList", "Database test failed", e);
                showMigrationError();
            }
        });
    }
    
    private void initializeViews() {
        // Header
        ImageView btnBack = findViewById(R.id.btnBack);
        com.google.android.material.floatingactionbutton.FloatingActionButton btnAdd = findViewById(R.id.btnAddFolder);
        
        // List
        listView = findViewById(R.id.listView);
        folders = new ArrayList<>();
        adapter = new FolderAdapter();
        listView.setAdapter(adapter);
        
        // Set up click listeners
        btnBack.setOnClickListener(v -> finish());
        btnAdd.setOnClickListener(v -> showAddFolderDialog());
        
        // Long press on add button to reset database (for debugging)
        btnAdd.setOnLongClickListener(v -> {
            new AlertDialog.Builder(this, R.style.ModernDialogTheme)
                .setTitle("Reset Database")
                .setMessage("This will delete all data and recreate the database with the correct schema. This is useful if you encounter migration errors. Continue?")
                .setPositiveButton("Reset", (dialog, which) -> {
                    resetDatabase();
                    loadFolders();
                })
                .setNegativeButton("Cancel", null)
                .show();
            return true;
        });
        
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Log.d("FolderList", "Item clicked at position: " + position);
            
            if (position >= 0 && position < folders.size()) {
                Folder folder = folders.get(position);
                Log.d("FolderList", "Opening folder: " + folder.name);
                openFolder(folder);
            } else {
                Log.e("FolderList", "Invalid position: " + position + ", folders size: " + folders.size());
            }
        });
        
        // Add long click listener for context menu
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            Log.d("FolderList", "Item long clicked at position: " + position);
            if (position >= 0 && position < folders.size()) {
                Folder folder = folders.get(position);
                showFolderContextMenu(folder);
            }
            return true;
        });
    }
    
    private void loadFolders() {
        executor.execute(() -> {
            try {
                Log.d("FolderList", "Starting to load folders...");
                
                // First, let's check if we can access the database
                int folderCount = database.folderDao().getFolderCount();
                Log.d("FolderList", "Total folders in DB: " + folderCount);
                
                // If no folders exist, create a default one for testing
                if (folderCount == 0) {
                    Log.d("FolderList", "No folders found, creating default folder...");
                    createDefaultFolder();
                }
                
                List<FolderDao.FolderWithDeckCount> foldersWithCount = database.folderDao().getFoldersWithDeckCount();
                Log.d("FolderList", "Folders with count query returned: " + foldersWithCount.size() + " items");
                
                runOnUiThread(() -> {
                    folders.clear();
                    for (FolderDao.FolderWithDeckCount folderWithCount : foldersWithCount) {
                        Folder folder = new Folder();
                        folder.id = folderWithCount.id;
                        folder.name = folderWithCount.name;
                        folder.description = folderWithCount.description;
                        folder.createdAt = folderWithCount.createdAt;
                        folder.updatedAt = folderWithCount.updatedAt;
                        folders.add(folder);
                    }
                    adapter.notifyDataSetChanged();
                    Log.d("FolderList", "Successfully loaded " + folders.size() + " folders");
                });
            } catch (Exception e) {
                Log.e("FolderList", "Error loading folders", e);
                e.printStackTrace();
                
                // If it's a migration issue, show user-friendly dialog
                if (e.getMessage() != null && (e.getMessage().contains("no such table") || 
                    e.getMessage().contains("migration") || e.getMessage().contains("schema") ||
                    e.getMessage().contains("Migration didn't properly handle"))) {
                    Log.d("FolderList", "Detected migration issue, showing user dialog...");
                    showMigrationError();
                    return;
                }
                
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error loading folders: " + e.getMessage(), 
                                 Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
    
    private void showMigrationError() {
        runOnUiThread(() -> {
            new AlertDialog.Builder(this, R.style.ModernDialogTheme)
                .setTitle("Database Migration Error")
                .setMessage("The database schema needs to be updated. This will reset all data and create a fresh database. Continue?")
                .setPositiveButton("Reset Database", (dialog, which) -> {
                    resetDatabase();
                    loadFolders();
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    finish(); // Close the activity
                })
                .setCancelable(false)
                .show();
        });
    }
    
    private void createDefaultFolder() {
        try {
            Folder defaultFolder = new Folder("Default Folder", "This is a default folder for testing");
            long folderId = database.folderDao().insertFolder(defaultFolder);
            Log.d("FolderList", "Created default folder with ID: " + folderId);
        } catch (Exception e) {
            Log.e("FolderList", "Error creating default folder", e);
        }
    }
    
    private void resetDatabase() {
        try {
            Log.d("FolderList", "Starting database reset...");
            
            // Close the current database connection
            if (database != null) {
                database.close();
            }
            
            // Delete the database file
            boolean deleted = deleteDatabase("quiz-db");
            Log.d("FolderList", "Database deleted: " + deleted);
            
            // Recreate the database with fresh schema
            database = AppDatabase.getDatabaseBuilder(this).build();
            Log.d("FolderList", "Database recreated successfully");
            
            // Create a default folder
            createDefaultFolder();
            
            Log.d("FolderList", "Database reset completed successfully");
            
            runOnUiThread(() -> {
                Toast.makeText(this, "Database reset completed", Toast.LENGTH_SHORT).show();
            });
            
        } catch (Exception e) {
            Log.e("FolderList", "Error resetting database", e);
            runOnUiThread(() -> {
                Toast.makeText(this, "Error resetting database: " + e.getMessage(), 
                             Toast.LENGTH_LONG).show();
            });
        }
    }
    
    private void showAddFolderDialog() {
        // Create custom dialog with Material Design styling
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.ModernDialogTheme);
        builder.setTitle("Create New Folder");
        
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_folder_edit, null);
        EditText etName = dialogView.findViewById(R.id.etFolderName);
        EditText etDescription = dialogView.findViewById(R.id.etFolderDescription);
        
        builder.setView(dialogView);
        builder.setPositiveButton("Create", null); // We'll set the listener after creating the dialog
        builder.setNegativeButton("Cancel", null);
        
        AlertDialog dialog = builder.create();
        
        // Set custom button styling
        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String name = etName.getText().toString().trim();
                String description = etDescription.getText().toString().trim();
                
                if (name.isEmpty()) {
                    etName.setError("Folder name cannot be empty");
                    return;
                }
                
                addFolder(name, description);
                dialog.dismiss();
            });
        });
        
        dialog.show();
    }
    
    private void addFolder(String name, String description) {
        executor.execute(() -> {
            try {
                Folder folder = new Folder(name, description);
                long folderId = database.folderDao().insertFolder(folder);
                
                runOnUiThread(() -> {
                    Toast.makeText(this, "Folder created successfully", Toast.LENGTH_SHORT).show();
                    loadFolders();
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error creating folder: " + e.getMessage(), 
                                 Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
    
    private void showFolderContextMenu(Folder folder) {
        Log.d("FolderList", "showFolderContextMenu called for folder: " + folder.name);
        
        if (isFinishing() || isDestroyed()) {
            Log.d("FolderList", "Activity is finishing, aborting context menu");
            return;
        }

        // Use simple array-based dialog that we know works
        String[] options = {"✏️ Rename Folder", "📝 Change Description", "🗑️ Delete Folder"};
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.ModernDialogTheme);
        builder.setTitle("📁 Folder Options");
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0:
                    Log.d("FolderList", "Rename option clicked");
                    showRenameFolderDialog(folder);
                    break;
                case 1:
                    Log.d("FolderList", "Change Description option clicked");
                    showChangeDescriptionDialog(folder);
                    break;
                case 2:
                    Log.d("FolderList", "Delete option clicked");
                    showDeleteFolderDialog(folder);
                    break;
            }
        });
        builder.show();
    }
    
    private void showChangeDescriptionDialog(Folder folder) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.ModernDialogTheme);
        builder.setTitle("Change Description");
        
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_folder_edit, null);
        EditText etName = dialogView.findViewById(R.id.etFolderName);
        EditText etDescription = dialogView.findViewById(R.id.etFolderDescription);
        
        // Hide the name field and focus on description
        etName.setVisibility(View.GONE);
        etDescription.setHint("Enter folder description");
        etDescription.setText(folder.description);
        
        builder.setView(dialogView);
        builder.setPositiveButton("Save", null);
        builder.setNegativeButton("Cancel", null);
        
        AlertDialog dialog = builder.create();
        
        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String description = etDescription.getText().toString().trim();
                
                updateFolderDescription(folder, description);
                dialog.dismiss();
            });
        });
        
        dialog.show();
    }
    
    private void updateFolderDescription(Folder folder, String description) {
        executor.execute(() -> {
            try {
                folder.description = description;
                folder.updatedAt = System.currentTimeMillis();
                database.folderDao().updateFolder(folder);
                
                runOnUiThread(() -> {
                    Toast.makeText(this, "Description updated successfully", Toast.LENGTH_SHORT).show();
                    loadFolders();
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error updating description: " + e.getMessage(), 
                                 Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
    
    private void showRenameFolderDialog(Folder folder) {
        // Create custom dialog with Material Design styling
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.ModernDialogTheme);
        builder.setTitle("Rename Folder");
        
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_folder_edit, null);
        EditText etName = dialogView.findViewById(R.id.etFolderName);
        EditText etDescription = dialogView.findViewById(R.id.etFolderDescription);
        
        etName.setText(folder.name);
        etDescription.setText(folder.description);
        
        builder.setView(dialogView);
        builder.setPositiveButton("Save", null);
        builder.setNegativeButton("Cancel", null);
        
        AlertDialog dialog = builder.create();
        
        // Set custom button styling
        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String name = etName.getText().toString().trim();
                String description = etDescription.getText().toString().trim();
                
                if (name.isEmpty()) {
                    etName.setError("Folder name cannot be empty");
                    return;
                }
                
                updateFolder(folder, name, description);
                dialog.dismiss();
            });
        });
        
        dialog.show();
    }
    
    private void updateFolder(Folder folder, String name, String description) {
        executor.execute(() -> {
            try {
                folder.name = name;
                folder.description = description;
                folder.updatedAt = System.currentTimeMillis();
                database.folderDao().updateFolder(folder);
                
                runOnUiThread(() -> {
                    Toast.makeText(this, "Folder updated successfully", Toast.LENGTH_SHORT).show();
                    loadFolders();
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error updating folder: " + e.getMessage(), 
                                 Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
    
    private void showDeleteFolderDialog(Folder folder) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.ModernDialogTheme);
        builder.setTitle("Delete Folder");
        builder.setMessage("Are you sure you want to delete '" + folder.name + "'? " +
                         "This will remove all deck associations but won't delete the decks themselves.");
        builder.setPositiveButton("Delete", (dialog, which) -> deleteFolder(folder));
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
    
    private void deleteFolder(Folder folder) {
        executor.execute(() -> {
            try {
                database.folderDao().deleteFolder(folder);
                
                runOnUiThread(() -> {
                    Toast.makeText(this, "Folder deleted successfully", Toast.LENGTH_SHORT).show();
                    loadFolders();
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error deleting folder: " + e.getMessage(), 
                                 Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
    
    private void openFolder(Folder folder) {
        // Open folder contents activity
        android.content.Intent intent = new android.content.Intent(this, FolderContentsActivity.class);
        intent.putExtra("folder_id", folder.id);
        intent.putExtra("folder_name", folder.name);
        startActivity(intent);
    }
    
    private class FolderAdapter extends ArrayAdapter<Folder> {
        
        public FolderAdapter() {
            super(FolderListActivity.this, 0, folders);
        }
        
        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            Log.d("FolderAdapter", "Creating view for position: " + position);
            
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_folder, parent, false);
                Log.d("FolderAdapter", "Created new view for position: " + position);
            }
            
            Folder folder = getItem(position);
            Log.d("FolderAdapter", "Folder at position " + position + ": " + (folder != null ? folder.name : "null"));
            
            TextView tvName = convertView.findViewById(R.id.tvFolderName);
            TextView tvDescription = convertView.findViewById(R.id.tvFolderDescription);
            TextView tvDeckCount = convertView.findViewById(R.id.tvDeckCount);
            
            if (folder != null) {
                tvName.setText(folder.name);
                tvDescription.setText(folder.description != null ? folder.description : "");
                
                // Get deck count for this folder
                executor.execute(() -> {
                    try {
                        int deckCount = database.deckFolderDao().getDeckCountInFolder(folder.id);
                        runOnUiThread(() -> {
                            tvDeckCount.setText(deckCount + " deck" + (deckCount != 1 ? "s" : ""));
                        });
                    } catch (Exception e) {
                        Log.e("FolderAdapter", "Error getting deck count", e);
                    }
                });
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