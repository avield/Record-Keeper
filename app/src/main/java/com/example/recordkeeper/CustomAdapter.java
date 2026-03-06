package com.example.recordkeeper;


import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.graphics.drawable.DrawableContainerCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;
import java.util.ArrayList;
import java.util.List;

public class CustomAdapter extends RecyclerView.Adapter<CustomAdapter.ViewHolder> implements Filterable {

    public interface onImageClickListener{
        void onImageClick(AlbumWithArtists entry);
    }
    public static class ViewHolder extends RecyclerView.ViewHolder{

        ImageView art;
        TextView artistName;
        TextView albumName;

        public ViewHolder(@NonNull View itemView){
            super(itemView);

            this.art = itemView.findViewById(R.id.listArtImageView);
            this.artistName = itemView.findViewById(R.id.artistTextView);
            this.albumName = itemView.findViewById(R.id.albumTextView);
        }

        public TextView getArtistName() { return artistName; }

        public TextView getAlbumName() { return albumName; }

        public ImageView getArt() { return art; }

    }

    private onImageClickListener listener;
    private List<AlbumWithArtists> fullList;
    private List<AlbumWithArtists> displayList;

    public CustomAdapter(){
        this.fullList = new ArrayList<>();
        this.displayList = new ArrayList<>();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View theInflatedLayout = LayoutInflater.from(parent.getContext()).inflate(R.layout.record_layout, parent, false);

        return new ViewHolder(theInflatedLayout);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StringBuilder sb = new StringBuilder();
        AlbumWithArtists entry = displayList.get(position);

        String path = entry.theAlbum.getArtPath();
        if (path != null && !path.isEmpty()){
            Uri uri = Uri.parse(path);
            holder.art.setImageURI(uri);
        } else {
            holder.art.setImageResource(R.drawable.vinyldefaultfixed);
        }
        for (Artist e : entry.artists){
            if (sb.length() > 0){
                sb.append(", ");
            }
            sb.append(e.getArtistName());
        }
        holder.albumName.setText(entry.theAlbum.getAlbumName());
        holder.albumName.setOnClickListener(v -> listener.onImageClick(entry));
        holder.art.setOnClickListener(v -> listener.onImageClick(entry));
        holder.artistName.setText(sb);
        holder.artistName.setOnClickListener(v -> listener.onImageClick(entry));
    }

    @Override
    public int getItemCount() {
        if (displayList == null){
            return 0;
        }
        return displayList.size();
    }

    public Filter getFilter(){
        return albumFilter;
    }

    private final Filter albumFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<AlbumWithArtists> filtered = new ArrayList<>();
            String query = (constraint == null) ? "" : constraint.toString().toLowerCase().trim();


            if (query.isEmpty()){
                filtered.addAll(fullList);
            } else{
                for (AlbumWithArtists a: fullList){
                    StringBuilder sb = new StringBuilder();
                    for (Artist artist : a.artists){
                        sb.append(artist.getArtistName()).append(" ");
                    }
                    if (a.theAlbum.getAlbumName().toLowerCase().contains(query)
                            || sb.toString().toLowerCase().contains(query)){
                        filtered.add(a);
                    }
                }
            }

            FilterResults results = new FilterResults();
            results.values = filtered;
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            if (displayList == null){
                return;
            }
            displayList.clear();
            displayList.addAll((List<AlbumWithArtists>) results.values);
            notifyDataSetChanged();
        }
    };

    public List<AlbumWithArtists> getDisplayList(){
        return displayList;
    }

    public void setDisplayList(List<AlbumWithArtists> displayList) {
        this.displayList = displayList;
    }

    public List<AlbumWithArtists> getFullList() {
        return fullList;
    }

    public void setFullList(List<AlbumWithArtists> fullList) {
        this.fullList.clear();
        this.fullList.addAll(fullList);

        this.displayList.clear();
        this.displayList.addAll(fullList);

        notifyDataSetChanged();
    }

    public onImageClickListener getListener() {
        return listener;
    }

    public void setListener(onImageClickListener listener) {
        this.listener = listener;
    }

}
