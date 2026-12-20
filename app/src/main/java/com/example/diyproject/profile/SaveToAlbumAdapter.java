package com.example.diyproject.profile;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.diyproject.databinding.ItemSaveToAlbumBinding;
import com.example.diyproject.service.classes.Album;

import java.util.List;

public class SaveToAlbumAdapter extends RecyclerView.Adapter<SaveToAlbumAdapter.ViewHolder> {

    public interface OnAlbumClickListener {
        void onAlbumClick(Album album);
    }

    private final List<Album> items;
    private final OnAlbumClickListener listener;

    public SaveToAlbumAdapter(List<Album> items, OnAlbumClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSaveToAlbumBinding binding = ItemSaveToAlbumBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Album album = items.get(position);
        holder.binding.tvAlbumName.setText(album.getName());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAlbumClick(album);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemSaveToAlbumBinding binding;

        ViewHolder(ItemSaveToAlbumBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
