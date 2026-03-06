package com.example.recordkeeper;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Album.class, Artist.class, AlbumArtistCross.class}, version = 4)
public abstract class RecordsDatabase extends RoomDatabase {

    private static volatile RecordsDatabase instance;

    public abstract AlbumDAO albumDAO();

    public abstract ArtistDAO artistDAO();

    public abstract AlbumArtistCrossDAO albumArtistCrossDAO();

    public abstract AlbumWithArtistsDAO albumWithArtistsDAO();

    public static RecordsDatabase getInstance(Context context){
        if (instance == null){
            synchronized (RecordsDatabase.class){
                if (instance == null){
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            RecordsDatabase.class,
                            "recordsDB")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }

}
