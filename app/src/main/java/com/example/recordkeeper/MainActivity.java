package com.example.recordkeeper;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class MainActivity extends AppCompatActivity {

    CustomAdapter adapter;
    RecyclerView latest;
    Intent selectionAct;
    private List<AlbumWithArtists> allAlbums;
    private List<AlbumWithArtists> latestFive;

    RecordsDatabase recordsDB;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        recordsDB = RecordsDatabase.getInstance(getApplicationContext());

        selectionAct = new Intent(MainActivity.this, SelectionActivity.class);
        Intent searchActivity = new Intent(MainActivity.this, SearchActivity.class);
        Intent entryAct = new Intent(MainActivity.this, EntryActivity.class);

        latest = findViewById(R.id.latestRecyclerView);
        adapter = new CustomAdapter();
        latest.setLayoutManager(new LinearLayoutManager(this));
        latest.setAdapter(adapter);
        loadAllAlbums();


        Button searchButton = findViewById(R.id.searchButton);
        searchButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(searchActivity);
            }
        });

        Button addButton = findViewById(R.id.addButton);
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(entryAct);
            }
        });

        Button randomButton = findViewById(R.id.randomButton);
        randomButton.setOnClickListener(v -> selectRandom(allAlbums, selectionAct));


    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAllAlbums();
    }

    public void selectRandom(List<AlbumWithArtists> currentList, Intent selectionAct){
        Toast myToast = new Toast(getApplicationContext());
        if (currentList == null){
            myToast.setText("Still loading! Try again in a little bit.");
            myToast.setGravity(Gravity.BOTTOM,0,0);
            myToast.setDuration(Toast.LENGTH_SHORT);
            myToast.show();
            return;
        }
        if (currentList.isEmpty()){
            myToast.setText("No albums loaded.");
            myToast.setGravity(Gravity.BOTTOM,0,0);
            myToast.setDuration(Toast.LENGTH_SHORT);
            myToast.show();
            return;
        }
        int n = ThreadLocalRandom.current().nextInt(currentList.size());
        selectionAct.putExtra("albumId", currentList.get(n).theAlbum.getAlbumId());
        startActivity(selectionAct);
    }

    private void loadAllAlbums(){
        new Thread(() -> {
            allAlbums = recordsDB.albumWithArtistsDAO().getAllArtistsAndAlbums();
            latestFive = recordsDB.albumWithArtistsDAO().getLastFiveAlbums();

            runOnUiThread(() -> {
                adapter.setFullList(latestFive);
                latest.setLayoutManager(new LinearLayoutManager(this));
                latest.setAdapter(adapter);
                adapter.setListener(entry -> {
                    selectionAct.putExtra("albumId", entry.theAlbum.getAlbumId());
                    startActivity(selectionAct);
                });
            });
        }).start();
    }
}