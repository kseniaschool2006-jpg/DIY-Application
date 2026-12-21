package com.example.diyproject.profile;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.diyproject.databinding.ItemAddAlbumBinding;
import com.example.diyproject.databinding.ItemAlbumBinding;
import com.example.diyproject.model.AlbumItemProfile;

import java.util.List;

public class SavedPostAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_ALBUM = 0;
    private static final int TYPE_ADD = 1;

    private final List<AlbumItemProfile> items;
    private final OnAlbumClickListener listener;

    public interface OnAlbumClickListener {
        void onAlbumClick(AlbumItemProfile album);
        void onAddClick();
    }

    public SavedPostAdapter(List<AlbumItemProfile> items, OnAlbumClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).isAddButton ? TYPE_ADD : TYPE_ALBUM;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());

        if (viewType == TYPE_ADD) {
            ItemAddAlbumBinding binding = ItemAddAlbumBinding.inflate(inflater, parent, false);
            return new AddViewHolder(binding);
        } else {
            ItemAlbumBinding binding = ItemAlbumBinding.inflate(inflater, parent, false);
            return new AlbumViewHolder(binding);
        }
    }

    @Override
    public void onBindViewHolder( RecyclerView.ViewHolder holder, int position) {
        AlbumItemProfile item = items.get(position);

        if (holder instanceof AlbumViewHolder) {
            AlbumViewHolder vh = (AlbumViewHolder) holder;

            vh.binding.tvAlbumTitle.setText(item.title);
            vh.binding.tvAlbumCount.setText(item.count + " инструкций");

            loadCoverImage(vh.binding.ivCover1, item.coverUrl1);
            loadCoverImage(vh.binding.ivCover2, item.coverUrl2);
            loadCoverImage(vh.binding.ivCover3, item.coverUrl3);

            vh.itemView.setOnClickListener(v -> {
                if (listener != null) listener.onAlbumClick(item);
            });

        } else if (holder instanceof AddViewHolder) {
            AddViewHolder vh = (AddViewHolder) holder;

            vh.binding.cardRoot.setOnClickListener(v -> {
                if (listener != null) listener.onAddClick();
            });
        }
    }

    private void loadCoverImage(ImageView imageView, String url) {
        if (url != null && !url.trim().isEmpty()) {
            Glide.with(imageView.getContext())
                    .load(url)
                    .centerCrop()
                    .into(imageView);
        } else {
            imageView.setImageDrawable(null);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class AlbumViewHolder extends RecyclerView.ViewHolder {
        private final ItemAlbumBinding binding;

        AlbumViewHolder(ItemAlbumBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    static class AddViewHolder extends RecyclerView.ViewHolder {
        private final ItemAddAlbumBinding binding;

        AddViewHolder(ItemAddAlbumBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
