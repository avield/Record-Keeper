package com.example.recordkeeper;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class Artist {

    @PrimaryKey (autoGenerate = true)
    private int artistId;
    private String artistName;

    public Artist(String artistName){
        this.artistName = artistName;
    }

    public String getArtistName() {
        return artistName;
    }

    public int getArtistId() {
        return artistId;
    }

    public void setArtistId(int artistId) {
        this.artistId = artistId;
    }
}
