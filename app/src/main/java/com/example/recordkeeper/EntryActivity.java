package com.example.recordkeeper;

import android.Manifest;
import android.app.SearchManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.HandlerThread;
import android.provider.MediaStore;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContract;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;
import java.util.UUID;

public class EntryActivity extends AppCompatActivity {

    private JSONObject jo;
    private Handler networkHandler;

    private ActivityResultLauncher<Uri> takePictureLauncher;
    private ActivityResultLauncher<String> pickImageLauncher;
    private Uri pickedImageUri;
    private Uri imageURI;
    RecordsDatabase recDB;

    EditText albumInput;
    EditText yearInput;
    EditText genreInput;
    EditText locInput;
    EditText artistInput;
    Button addButton;
    Button searchOnlineButton;
    Button takePicButton;
    Button choosePicButton;
    String coverUriString;
    TextView artPathTV;
    Toast myToast;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_entry);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        myToast = new Toast(getApplicationContext());

        recDB = RecordsDatabase.getInstance(getApplicationContext());

        albumInput = findViewById(R.id.albumEditText);
        yearInput = findViewById(R.id.yearEditText);
        genreInput = findViewById(R.id.genreEditText);
        locInput = findViewById(R.id.locEditText);
        artistInput = findViewById(R.id.artistEditText);
        artPathTV = findViewById(R.id.artPathTV);

        addButton = findViewById(R.id.addEntryButton);

        searchOnlineButton = findViewById(R.id.searchOnlineButton);


        takePicButton = findViewById(R.id.pictureButton);
        choosePicButton = findViewById(R.id.choosePicButton);

        //This launcher was written with the help of AI (see README for full citation links)
        takePictureLauncher = registerForActivityResult(new ActivityResultContracts.TakePicture(), result -> {
            if (result != null && result) {
                coverUriString = imageURI.toString();
                artPathTV.setText(coverUriString);
            }
        });

        takePicButton.setOnClickListener(v -> openCamera());
        choosePicButton.setOnClickListener(v -> openImagePicker());
        searchOnlineButton.setOnClickListener(v -> openGoogle());


        addButton.setOnClickListener(v -> addEntry());

    } //End onCreate

    //This function was created with the assistance of AI (see README for full citation and chat links)
    private void openImagePicker(){
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, 101);
    }

    //This function was created with the assistance of AI (see README for full citation and chat links)
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Uri uri = null;
        String localPath = null;
        if (requestCode == 101 && resultCode == RESULT_OK && data != null){
            uri = data.getData();
            if (uri != null){

                File coversDir = new File(getFilesDir(), "covers");
                if (!coversDir.exists()){
                    coversDir.mkdirs();
                }

                String fileName = UUID.randomUUID().toString() + ".jpg";
                File destFile = new File(coversDir, fileName);

                try (InputStream in = getContentResolver().openInputStream(uri);
                     OutputStream out = new FileOutputStream(destFile)){
                    byte[] buffer = new byte[8192];
                    int len;
                    while ((len = in.read(buffer)) != -1){
                        out.write(buffer, 0, len);
                    }
                } catch (IOException e){
                    e.printStackTrace();
                    Toast.makeText(this, "Error saving cover image", Toast.LENGTH_SHORT).show();
                    return;
                }

                localPath = destFile.getPath();

                final int takeFlags = (int) (data.getFlags()
                        & (Intent.FLAG_GRANT_READ_URI_PERMISSION
                        | Intent.FLAG_GRANT_WRITE_URI_PERMISSION));
                try{
                    getContentResolver().takePersistableUriPermission(uri, takeFlags);
                } catch (SecurityException e){
                    e.printStackTrace();
                }
            }
        }
        if (uri != null) {
            artPathTV.setText(localPath);
            coverUriString = localPath;
        }
    }

    //This function was created with the assistance of AI (see README for full citation and chat links)
    private void openCamera(){
        File photoFile = new File(
                getExternalFilesDir(Environment.DIRECTORY_PICTURES), "photo-"
                + System.currentTimeMillis() + ".jpg");

        imageURI = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photoFile);
        takePictureLauncher.launch(imageURI);

    }

    private List<Integer> getEnteredArtists(String artistIn, List<Artist> allArtists) {
        String[] artistNames = artistIn.split("\\s*,\\s*");
        List<Integer> enteredArtists = new ArrayList<>();
        //Checking every artist entered, either get an artistId or make one
        for (String name : artistNames){
            int presentFlag = 0;
            for (Artist a : allArtists){
                if (a.getArtistName().equals(name)){
                    presentFlag = 1;
                    enteredArtists.add(a.getArtistId());
                    break;
                }
            }
            if (presentFlag == 0){
                Artist newArtist = new Artist(name);
                long newId = recDB.artistDAO().insertArtist(newArtist);
                enteredArtists.add((int)newId);
            }
        }
        return enteredArtists;
    }

    private void openGoogle(){
        String album = albumInput.getText().toString();
        String artist = artistInput.getText().toString();
        Intent intent = new Intent(Intent.ACTION_WEB_SEARCH);
        new AlertDialog.Builder(this)
                .setTitle("Online Search")
                .setMessage("Search online for an image and save it. Then use the Choose Picture button to set it as the album cover.")
                .setPositiveButton("OK", ((dialog, which) -> {
                    intent.putExtra(SearchManager.QUERY, "vinyl album cover art " + artist + " " + album);
                    startActivity(intent);
                }))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void addEntry(){
        new Thread(()-> {
            //Extracting user input
            String albumIn = albumInput.getText().toString();
            String genreIn = genreInput.getText().toString();
            String locIn = locInput.getText().toString();
            String artistIn = artistInput.getText().toString();
            int yearIn = Integer.parseInt(yearInput.getText().toString());

            //Testing for duplicates
            List<Album> currentList = recDB.albumDAO().getAllAlbums();
            for (Album a : currentList){
                if (a.getAlbumName().equals(albumIn) && a.getYear() == yearIn){
                    runOnUiThread(()->{
                        myToast.setText("Duplicate found! Failed to add entry.");
                        myToast.setGravity(Gravity.BOTTOM,0,0);
                        myToast.setDuration(Toast.LENGTH_SHORT);
                        myToast.show();
                        finish();
                    });
                }
            }

            //Create new album and add it to DB
            Album newAlbum = new Album(albumIn, artistIn);
            newAlbum.setGenre(genreIn);
            newAlbum.setYear(yearIn);
            newAlbum.setLocation(locIn);
            if (coverUriString != null){
                newAlbum.setArtPath(coverUriString);
            }
            newAlbum.setDateAdded(System.currentTimeMillis());
            long albumId = recDB.albumDAO().insertAlbum(newAlbum);

            List<Artist> allArtists = recDB.artistDAO().getAllArtists();
            List<Integer> enteredArtists = getEnteredArtists(artistIn, allArtists);

            //Adding the album to the join table for every artist.
            for (Integer i : enteredArtists){
                AlbumArtistCross newEntry = new AlbumArtistCross((int)albumId, i);
                recDB.albumArtistCrossDAO().insert(newEntry);
            }

            runOnUiThread(()->{
                myToast.setText("Record added!");
                myToast.setGravity(Gravity.BOTTOM,0,0);
                myToast.setDuration(Toast.LENGTH_SHORT);
                myToast.show();
            });


            finish();
        }).start();
    }

}
