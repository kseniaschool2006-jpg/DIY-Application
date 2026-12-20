package com.example.diyproject.profile;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.diyproject.R;
import com.example.diyproject.databinding.ItemUserCreatedPhotoBinding;
import com.example.diyproject.model.PostItemProfile;

import java.util.List;

public class UserCreatedAdapter extends RecyclerView.Adapter<UserCreatedAdapter.ViewHolder>{

    public interface OnItemClickListener {
        void onItemClick(PostItemProfile item);
    }

    private final List<PostItemProfile> items;
    private final OnItemClickListener listener;

    public UserCreatedAdapter(List<PostItemProfile> items, OnItemClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        ItemUserCreatedPhotoBinding binding = ItemUserCreatedPhotoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder( ViewHolder holder, int position) {
        PostItemProfile item = items.get(position);

        if (item.getImageUri() != null && !item.getImageUri().trim().isEmpty()) {
            Glide.with(holder.binding.ivItemPhoto.getContext())
                    .load(item.getImageUri())
                    .placeholder(R.drawable.post_image)
                    .error(R.drawable.post_image)
                    .centerCrop()
                    .into(holder.binding.ivItemPhoto);
        } else if (item.getImageResId() != 0) {
            holder.binding.ivItemPhoto.setImageResource(item.getImageResId());
        } else {
            holder.binding.ivItemPhoto.setImageResource(R.drawable.post_image);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemUserCreatedPhotoBinding binding;

        public ViewHolder( ItemUserCreatedPhotoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
