package com.example.recordkeeper;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ArtistDAO {

    @Insert
    long insertArtist(Artist a);

    @Update
    void updateArtist(Artist a);

    @Delete
    void deleteArtist(Artist a);

    @Query("Select * from Artist where artistId = :id")
    Artist getArtistId(int id);

    @Query("Select * from Artist")
    List<Artist> getAllArtists();
}
