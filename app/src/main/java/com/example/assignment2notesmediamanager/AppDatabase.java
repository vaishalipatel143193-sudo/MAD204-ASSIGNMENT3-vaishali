package com.example.assignment2notesmediamanager;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Note.class, Favorite.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "notes_db")
                    .allowMainThreadQueries() // for simplicity in this assignment
                    .build();
        }
        return instance;
    }

    public abstract NoteDao noteDao();

    public abstract FavoriteDao favoriteDao();
}