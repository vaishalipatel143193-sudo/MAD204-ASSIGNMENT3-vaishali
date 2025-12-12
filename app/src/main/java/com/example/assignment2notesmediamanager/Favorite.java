package com.example.assignment2notesmediamanager;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class Favorite {
    @PrimaryKey(autoGenerate = true)
    public int favId;


    public int noteId;
}