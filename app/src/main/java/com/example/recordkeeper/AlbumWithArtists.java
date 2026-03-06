package com.example.recordkeeper;

import androidx.room.Embedded;
import androidx.room.Junction;
import androidx.room.Relation;

import java.util.List;

public class AlbumWithArtists {
    @Embedded
    public Album theAlbum;


    @Relation(
            parentColumn = "albumId",
            entityColumn = "artistId",
            associateBy = @Junction(AlbumArtistCross.class))
    public List<Artist> artists;


}
