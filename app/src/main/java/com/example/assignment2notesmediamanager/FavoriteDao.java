package com.example.assignment2notesmediamanager;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface FavoriteDao {
    @Insert
    long insert(Favorite fav);


    @Delete
    void delete(Favorite fav);


    @Query("SELECT * FROM Favorite")
    List<Favorite> getAll();


    @Query("SELECT noteId FROM Favorite")
    List<Integer> getFavoriteNoteIds();


    @Query("SELECT COUNT(*) FROM Favorite WHERE noteId = :noteId")
    int isFavorite(int noteId);


    @Query("DELETE FROM Favorite WHERE noteId = :noteId")
    void deleteByNoteId(int noteId);
}