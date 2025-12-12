package com.example.assignment2notesmediamanager;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;

public class JsonUtil {
    public static String exportNotes(List<Note> notes) {
        return new Gson().toJson(notes);
    }


    public static List<Note> importNotes(String json) {
        Type t = new TypeToken<List<Note>>() {
        }.getType();
        return new Gson().fromJson(json, t);
    }
}