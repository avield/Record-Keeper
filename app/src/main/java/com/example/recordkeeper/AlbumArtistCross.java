package com.example.recordkeeper;

import androidx.room.Entity;

@Entity(primaryKeys = {"albumId", "artistId"})
public class AlbumArtistCross {
    public int albumId;
    public int artistId;

    public AlbumArtistCross(int albumId, int artistId){
        this.albumId = albumId;
        this.artistId = artistId;
    }
}
