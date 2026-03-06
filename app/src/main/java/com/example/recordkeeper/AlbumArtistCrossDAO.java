package com.example.recordkeeper;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface AlbumArtistCrossDAO {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(AlbumArtistCross cross);

    @Delete
    void deleteAlbum(AlbumArtistCross cross);

    @Query("Delete from AlbumArtistCross where albumId = :albumId AND artistId = :artistId")
    void deleteByIds(int albumId, int artistId);

    @Query("Delete from AlbumArtistCross where albumId = :albumId")
    void deleteLinksForAlbum(int albumId);

    @Query("Delete from AlbumArtistCross where artistId = :artistId")
    void deleteLinksForArtist(int artistId);

    @Query("Select Artist.* from Artist INNER JOIN AlbumArtistCross ON Artist.artistId = AlbumArtistCross.artistId WHERE AlbumArtistCross.albumId = :albumId")
    List<Artist> getArtistsForAlbum(int albumId);

    @Query("Select Album.* from Album INNER JOIN AlbumArtistCross ON Album.albumId = AlbumArtistCross.albumId where AlbumArtistCross.artistId = :artistId")
    List<Album> getAlbumsForArtist(int artistId);

    @Query("Select * from Album")
    List<AlbumArtistCross> getAllAlbumsAndArtists();
}
