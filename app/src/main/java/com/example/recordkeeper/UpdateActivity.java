package com.example.recordkeeper;

import android.app.SearchManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;
import java.util.UUID;

public class UpdateActivity extends AppCompatActivity {
    private ActivityResultLauncher<Uri> takePictureLauncher;
    private ActivityResultLauncher<String> pickImageLauncher;
    private Uri pickedImageUri;
    private Uri imageURI;
    private List<Artist> artistsOnSelected;
    RecordsDatabase recDB;

    EditText albumInput;
    EditText yearInput;
    EditText genreInput;
    EditText locInput;
    EditText artistInput;
    Button updateButton;
    Button searchOnlineButton;
    Button takePicButton;
    Button choosePicButton;
    String coverUriString;
    TextView artPathTV;
    Toast myToast;

    Album selected;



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
        int albumId = this.getIntent().getIntExtra("albumId", 0);
        loadAlbum(albumId);

        updateButton = findViewById(R.id.addEntryButton);
        updateButton.setText("Update Record");

        albumInput = findViewById(R.id.albumEditText);
        yearInput = findViewById(R.id.yearEditText);
        genreInput = findViewById(R.id.genreEditText);
        locInput = findViewById(R.id.locEditText);
        artPathTV = findViewById(R.id.artPathTV);
        artistInput = findViewById(R.id.artistEditText);


        searchOnlineButton = findViewById(R.id.searchOnlineButton);


        takePicButton = findViewById(R.id.pictureButton);
        choosePicButton = findViewById(R.id.choosePicButton);

        //This launcher was written with the help of AI (see README for full citation links)
        takePictureLauncher = registerForActivityResult(new ActivityResultContracts.TakePicture(), result -> {
            if (result != null && result) {
                coverUriString = imageURI.toString();
            }
        });

        takePicButton.setOnClickListener(v -> openCamera());
        choosePicButton.setOnClickListener(v -> openImagePicker());
        searchOnlineButton.setOnClickListener(v -> openGoogle());

        updateButton.setOnClickListener(v -> updateEntry()); //End addButton onClick

    }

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
                + System.currentTimeMillis() + ",jpg");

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

    /**
     * This method opens the default internet search on the device and searches for the
     * artist and album that the user has already entered into the text fields. However,
     * since that might be annoying and since it does not automatically return from search,
     * the dialog message first informs the user what will happen how to use the feature.
     * They can then decide if they want to continue (OK) or Cancel.
     */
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

    /**
     * This method starts a thread to retrieve all artists for the selected album from
     * the database.
     */
    public void loadArtistList(){
        new Thread(() -> {
            artistsOnSelected = recDB.albumWithArtistsDAO().getArtists(selected.getAlbumId());
            StringBuilder sb = new StringBuilder();
            for (Artist a : artistsOnSelected){
                if (sb.length() > 0){
                    sb.append(", ");
                }
                sb.append(a.getArtistName());
            }

            runOnUiThread(() -> artistInput.setText(sb.toString()));
        }).start();
    }

    /**
     * This method starts a thread to retrieve the selected album from the database. It
     * uses the albumId that is sent to the activity to get the album the user selected.
     *
     * @param albumId int, the album the user selected in the previous screens. 
     */
    public void loadAlbum(int albumId){
        new Thread(() -> {
            selected = recDB.albumDAO().getAlbum(albumId);
            loadArtistList();

            runOnUiThread(() -> {
                albumInput.setText(selected.getAlbumName());
                yearInput.setText(String.valueOf(selected.getYear()));
                genreInput.setText(selected.getGenre());
                locInput.setText(selected.getLocation());
                if (selected.getArtPath() != null){
                    artPathTV.setText(selected.getArtPath());
                }
            });
        }).start();
    }

    public void updateEntry(){
        new Thread(()->{

            //Extracting user input
            String albumIn = albumInput.getText().toString();
            String genreIn = genreInput.getText().toString();
            String locIn = locInput.getText().toString();
            String artistIn = artistInput.getText().toString();
            int yearIn = Integer.parseInt(yearInput.getText().toString());

            //Updating selected album object and update the DB
            selected.setAlbumName(albumIn);
            selected.setArtistName(artistIn);
            selected.setGenre(genreIn);
            selected.setYear(yearIn);
            selected.setLocation(locIn);
            if (coverUriString != null){
                selected.setArtPath(coverUriString);
            }
            recDB.albumDAO().updateAlbum(selected);

            //This is the tricky part. A join table shouldn't be updated because Room messes it up.
            //Instead: if the there has been no change to the artists, leave it alone. If there
            //has been a change, I need to delete current entries and add new ones.
            List<Artist> allArtists = recDB.artistDAO().getAllArtists();
            List<Integer> enteredArtists = getEnteredArtists(artistIn, allArtists);
            boolean change = false;
            for (Artist a : artistsOnSelected){
                if (!enteredArtists.contains(Integer.valueOf(a.getArtistId()))){
                    change = true;
                }
            }
            //If the entered ArtistIDs do not match the Artists already recorded, a change has
            //happened. Delete old join table entries and make new ones
            if (change){
                recDB.albumArtistCrossDAO().deleteLinksForAlbum(selected.getAlbumId());
            }

            //Adding the album to the join table for every artist.
            for (Integer i : enteredArtists){
                AlbumArtistCross newEntry = new AlbumArtistCross(selected.getAlbumId(), i);
                recDB.albumArtistCrossDAO().insert(newEntry);
            }

            runOnUiThread(()->{
                myToast.setText("Record updated!");
                myToast.setGravity(Gravity.BOTTOM,0,0);
                myToast.setDuration(Toast.LENGTH_SHORT);
                myToast.show();
            });

            finish();
        }).start();
    }
}
