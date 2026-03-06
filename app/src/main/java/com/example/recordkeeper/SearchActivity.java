package com.example.recordkeeper;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.SearchView;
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

public class SearchActivity extends AppCompatActivity {

    RecyclerView showList;
    private List<AlbumWithArtists> allAlbums;
    CustomAdapter adapter;
    RecordsDatabase recordsDB;
    Intent selectionAct;

    Button addButton;
    Button random;
    SearchView userSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_search);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        recordsDB = RecordsDatabase.getInstance(this);

        adapter = new CustomAdapter();
        showList = findViewById(R.id.searchRecyclerView);
        showList.setLayoutManager(new LinearLayoutManager(this));
        showList.setAdapter(adapter);
        userSearch = findViewById(R.id.searchView);

        selectionAct = new Intent(this, SelectionActivity.class);
        Intent entryAct = new Intent(this, EntryActivity.class);

        loadAllAlbums();


        userSearch.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.getFilter().filter(newText);
                return true;
            }

            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.getFilter().filter(query);
                return true;
            }
        });

        addButton = findViewById(R.id.addFromSearchButton);
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(entryAct);
            }
        });

        random = findViewById(R.id.randomButton2);
        random.setOnClickListener(v -> selectRandom(adapter.getDisplayList(), selectionAct));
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
        if (currentList.size() <= 0){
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

    @Override
    protected void onResume() {
        super.onResume();
        loadAllAlbums();
    }

    private void loadAllAlbums(){
        new Thread(() -> {
            allAlbums = recordsDB.albumWithArtistsDAO().getAllArtistsAndAlbums();
            allAlbums.sort((a1, a2) -> a1.theAlbum.getArtistName().compareToIgnoreCase(a2.theAlbum.getArtistName()));
            runOnUiThread(()->{
                adapter.setFullList(allAlbums);
                adapter.setListener(entry -> {
                    selectionAct.putExtra("albumId", entry.theAlbum.getAlbumId());
                    startActivity(selectionAct);
                });
                showList.setLayoutManager(new LinearLayoutManager(this));
                showList.setAdapter(adapter);
                showList.refreshDrawableState();
            });
        }).start();
    }

}