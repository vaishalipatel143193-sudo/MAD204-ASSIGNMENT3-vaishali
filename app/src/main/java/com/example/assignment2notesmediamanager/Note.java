package com.example.assignment2notesmediamanager;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class Note {
    @PrimaryKey(autoGenerate = true)
    public int id;


    public String title;
    public String content;
    public String mediaUri; // store as string or null
}