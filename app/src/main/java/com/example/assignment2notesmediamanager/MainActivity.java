package com.example.assignment2notesmediamanager;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    NotesAdapter adapter;
    List<Note> notes;
    AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = AppDatabase.getInstance(this);


        recyclerView = findViewById(R.id.recyclerNotes);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));


        notes = db.noteDao().getAll();
        adapter = new NotesAdapter(notes, this);
        recyclerView.setAdapter(adapter);


        Button btnAdd = findViewById(R.id.btnAdd);
        Button btnSettings = findViewById(R.id.btnSettings);
        Button btnFavorites = findViewById(R.id.btnFavorites);
        Button btnExport = findViewById(R.id.btnExport);
        Button btnImport = findViewById(R.id.btnImport);
        Button btnSaveFile = findViewById(R.id.btnSaveFile);
        Button btnLoadFile = findViewById(R.id.btnLoadFile);


        btnAdd.setOnClickListener(v -> startActivity(new Intent(this, AddNoteActivity.class)));
        btnSettings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        btnFavorites.setOnClickListener(v -> startActivity(new Intent(this, FavoritesActivity.class)));


        btnExport.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED && checkSelfPermission(Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED) {
                    String json = JsonUtil.exportNotes(db.noteDao().getAll());
                    android.util.Log.d("EXPORT_JSON", json);
                    android.widget.Toast.makeText(this, "Exported JSON logged", android.widget.Toast.LENGTH_SHORT).show();
                } else {
                    requestStoragePermission();
                }
            } else {
                if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                    String json = JsonUtil.exportNotes(db.noteDao().getAll());
                    android.util.Log.d("EXPORT_JSON", json);
                    android.widget.Toast.makeText(this, "Exported JSON logged", android.widget.Toast.LENGTH_SHORT).show();
                } else {
                    requestStoragePermission();
                }
            }

        });


        btnImport.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED && checkSelfPermission(Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED) {
                    android.content.ClipboardManager cm = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                    if (cm != null && cm.hasPrimaryClip()) {
                        CharSequence text = cm.getPrimaryClip().getItemAt(0).getText();
                        if (text != null) {
                            java.util.List<Note> imported = JsonUtil.importNotes(text.toString());
                            for (Note n : imported) {
                                n.id = 0; // ensure new id
                                db.noteDao().insert(n);
                            }
                            notes.clear();
                            notes.addAll(db.noteDao().getAll());
                            adapter.notifyDataSetChanged();
                            android.widget.Toast.makeText(this, "Imported notes", android.widget.Toast.LENGTH_SHORT).show();
                        }
                    }
                } else {
                    requestStoragePermission();
                }
            } else {
                if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {

                    android.content.ClipboardManager cm = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                    if (cm != null && cm.hasPrimaryClip()) {
                        CharSequence text = cm.getPrimaryClip().getItemAt(0).getText();
                        if (text != null) {
                            java.util.List<Note> imported = JsonUtil.importNotes(text.toString());
                            for (Note n : imported) {
                                n.id = 0; // ensure new id
                                db.noteDao().insert(n);
                            }
                            notes.clear();
                            notes.addAll(db.noteDao().getAll());
                            adapter.notifyDataSetChanged();
                            android.widget.Toast.makeText(this, "Imported notes", android.widget.Toast.LENGTH_SHORT).show();
                        }
                    }
                } else {
                    requestStoragePermission();
                }
            }
        });


        btnSaveFile.setOnClickListener(v -> {
            FileUtil.saveTitles(this, db.noteDao().getAll());
            android.widget.Toast.makeText(this, "Saved backup.txt", android.widget.Toast.LENGTH_SHORT).show();
        });


        btnLoadFile.setOnClickListener(v -> {
            String content = FileUtil.readTitles(this);
            android.app.AlertDialog.Builder b = new android.app.AlertDialog.Builder(this);
            b.setTitle("backup.txt").setMessage(content.isEmpty() ? "(empty)" : content).setPositiveButton("OK", null).show();
        });

        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED){
            startService(new Intent(this, ReminderService.class));
        }else {
            requestStorageNotificationPermission();
        }

    }

    @Override
    protected void onResume() {
        super.onResume();
        notes.clear();
        notes.addAll(db.noteDao().getAll());
        adapter.notifyDataSetChanged();
    }

    private void requestStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO}, 101);
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 101);
        }
    }
    private void requestStorageNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 102);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permission Granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}