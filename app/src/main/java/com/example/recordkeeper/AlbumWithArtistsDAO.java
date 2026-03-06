package com.example.recordkeeper;

import androidx.room.Dao;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

@Dao
public interface AlbumWithArtistsDAO {
    @Transaction
    @Query("Select * from Album")
    public List<AlbumWithArtists> getAllArtistsAndAlbums();

    @Transaction
    @Query("Select * from Album order by dateAdded DESC LIMIT 5")
    List<AlbumWithArtists> getLastFiveAlbums();

    @Transaction
    @Query("Select Artist.* from Artist INNER JOIN AlbumArtistCross ON Artist.artistId = AlbumArtistCross.artistId where AlbumArtistCross.albumId = :albumId")
    public List<Artist> getArtists(int albumId);
}
