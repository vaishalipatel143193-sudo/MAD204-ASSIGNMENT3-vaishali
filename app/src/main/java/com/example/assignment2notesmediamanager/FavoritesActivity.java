package com.example.assignment2notesmediamanager;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class FavoritesActivity extends AppCompatActivity {

    RecyclerView rv;
    FavoritesAdapter adapter;
    List<Note> favNotes = new ArrayList<>();
    AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_favorites);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = AppDatabase.getInstance(this);


        rv = findViewById(R.id.recyclerFav);
        rv.setLayoutManager(new LinearLayoutManager(this));


        List<Integer> ids = db.favoriteDao().getFavoriteNoteIds();
        for (Integer id : ids) {
            Note n = db.noteDao().getNoteById(id);
            if (n != null) favNotes.add(n);
        }


        adapter = new FavoritesAdapter(favNotes, this);
        rv.setAdapter(adapter);
    }
}