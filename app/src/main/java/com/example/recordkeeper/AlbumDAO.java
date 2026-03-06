package com.example.recordkeeper;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface AlbumDAO {

    @Insert
    long insertAlbum(Album a);

    @Update
    void updateAlbum(Album a);

    @Delete
    void deleteAlbum(Album a);

    @Query("Select * from Album where albumId = :id")
    Album getAlbum(int id);

    @Query("Select * from Album")
    List<Album> getAllAlbums();
}
