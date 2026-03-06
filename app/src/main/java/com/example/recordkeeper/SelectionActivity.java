package com.example.recordkeeper;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class SelectionActivity extends AppCompatActivity {

    TextView artistTV;
    TextView albumTV;
    TextView yearTV;
    TextView locTV;
    TextView genreTV;
    ImageView artIV;
    Button deleteButton;
    Button editButton;
    private Album selection;
    private List<Artist> aList;
    Toast myToast;

    RecordsDatabase recordsDB;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_select);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Toast myToast = new Toast(getApplicationContext());
        recordsDB = RecordsDatabase.getInstance(getApplicationContext());

        int albumId = this.getIntent().getIntExtra("albumId", 0);

        artistTV = findViewById(R.id.artistSelectedTV);
        albumTV = findViewById(R.id.albumSelectedTV);
        yearTV = findViewById(R.id.yearTV);
        locTV = findViewById(R.id.locTV);
        genreTV = findViewById(R.id.genreTV);
        artIV = findViewById(R.id.selectedArtIV);
        deleteButton = findViewById(R.id.deleteButton);
        editButton = findViewById(R.id.editButton);

        loadAlbum(albumId);

        deleteButton.setOnClickListener(v -> deleteAlbum(selection));

        editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent update = new Intent(getApplicationContext(), UpdateActivity.class);
                update.putExtra("albumId", selection.getAlbumId());
                startActivity(update);
            }
        });

    }

    public void deleteAlbum(Album selection){
        new Thread(() -> {
            List<Artist> artists = recordsDB.albumWithArtistsDAO().getArtists(selection.getAlbumId());
            for (Artist a: artists){
                recordsDB.albumArtistCrossDAO().deleteByIds(selection.getAlbumId(),a.getArtistId());
            }
            recordsDB.albumDAO().deleteAlbum(selection);
            runOnUiThread(()->{
                myToast.setText("Record updated!");
                myToast.setGravity(Gravity.BOTTOM,0,0);
                myToast.setDuration(Toast.LENGTH_SHORT);
                myToast.show();
            });
        }).start();
    }

    public void loadAlbum(int albumId){
        new Thread(() -> {
            selection = recordsDB.albumDAO().getAlbum(albumId);
            loadArtistList();

            runOnUiThread(() -> {
                albumTV.setText(selection.getAlbumName());
                yearTV.setText(String.valueOf(selection.getYear()));
                locTV.setText(selection.getLocation());
                genreTV.setText(selection.getGenre());
                if (selection.getArtPath() != null){
                    artIV.setImageURI(Uri.parse(selection.getArtPath()));
                } else {
                    artIV.setImageResource(R.drawable.vinyldefaultfixed);
                }
            });
        }).start();
    }

    public void loadArtistList(){
        new Thread(() -> {
            aList = recordsDB.albumWithArtistsDAO().getArtists(selection.getAlbumId());
            StringBuilder sb = new StringBuilder();
            for (Artist e : aList){
                if (sb.length() > 0){
                    sb.append(", ");
                }
                sb.append(e.getArtistName());
            }
            runOnUiThread(() -> artistTV.setText(sb));
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (selection != null){
            loadAlbum(selection.getAlbumId());
        }
    }
}
