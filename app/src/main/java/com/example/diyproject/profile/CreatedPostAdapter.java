package com.example.diyproject.profile;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.diyproject.R;
import com.example.diyproject.databinding.ItemCreatedPostBinding;
import com.example.diyproject.model.PostItemProfile;

import java.util.List;

public class CreatedPostAdapter extends RecyclerView.Adapter<CreatedPostAdapter.ViewHolder>{

    public interface OnPostClickListener {
        void onPostClick(PostItemProfile item);
        void onEditClick(PostItemProfile item);
    }

    private final List<PostItemProfile> items;
    private final OnPostClickListener listener;

    public CreatedPostAdapter(List<PostItemProfile> items, OnPostClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        ItemCreatedPostBinding binding = ItemCreatedPostBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        PostItemProfile item = items.get(position);

        if (item.getImageUri() != null && !item.getImageUri().trim().isEmpty()) {
            Glide.with(holder.binding.ivPostImage.getContext())
                    .load(item.getImageUri())
                    .placeholder(R.drawable.post_image)
                    .error(R.drawable.post_image)
                    .into(holder.binding.ivPostImage);
        } else if (item.getImageResId() != 0) {
            holder.binding.ivPostImage.setImageResource(item.getImageResId());
        } else {
            holder.binding.ivPostImage.setImageResource(R.drawable.post_image);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPostClick(item);
            }
        });

        holder.binding.btnEditPost.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemCreatedPostBinding binding;

        ViewHolder( ItemCreatedPostBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
