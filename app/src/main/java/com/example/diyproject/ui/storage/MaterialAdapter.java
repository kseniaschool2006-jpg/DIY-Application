package com.example.diyproject.ui.storage;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.diyproject.R;
import com.example.diyproject.databinding.ItemMaterialCardBinding;
import com.example.diyproject.service.classes.Category;
import com.example.diyproject.service.classes.Material;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MaterialAdapter extends RecyclerView.Adapter<MaterialAdapter.ViewHolder> {

    public interface OnMaterialClickListener {
        void onCardClick(Material item);
        void onSettingsClick(Material item);
        default void onDeleteClick(Material item) {}
    }

    private final List<Material> items;
    private final boolean showSettings;
    private final boolean showDelete;
    private final boolean showCheckBox;
    private final Set<Integer> selectedPositions = new HashSet<>();
    private final OnMaterialClickListener clickListener;

    public MaterialAdapter(List<Material> items, boolean showSettings, boolean showCheckBox, OnMaterialClickListener clickListener) {
        this(items, showSettings, false, showCheckBox, null, clickListener);
    }

    public MaterialAdapter(List<Material> items, boolean showSettings, boolean showCheckBox, List<String> preSelectedTitles, OnMaterialClickListener clickListener) {
        this(items, showSettings, false, showCheckBox, preSelectedTitles, clickListener);
    }

    public MaterialAdapter(List<Material> items, boolean showSettings, boolean showDelete, boolean showCheckBox, OnMaterialClickListener clickListener) {
        this(items, showSettings, showDelete, showCheckBox, null, clickListener);
    }

    public MaterialAdapter(List<Material> items, boolean showSettings, boolean showDelete, boolean showCheckBox, List<String> preSelectedTitles, OnMaterialClickListener clickListener) {
        this.items = items != null ? items : new ArrayList<>();
        this.showSettings = showSettings;
        this.showDelete = showDelete;
        this.showCheckBox = showCheckBox;
        this.clickListener = clickListener;

        if (preSelectedTitles != null && !preSelectedTitles.isEmpty()) {
            for (int i = 0; i < this.items.size(); i++) {
                Material m = this.items.get(i);
                if (m != null && m.getTitle() != null && preSelectedTitles.contains(m.getTitle())) {
                    selectedPositions.add(i);
                }
            }
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ItemMaterialCardBinding binding;

        public ViewHolder(@NonNull ItemMaterialCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMaterialCardBinding binding = ItemMaterialCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Material item = items.get(position);
        if (item == null) return;

        if (item.getImageUri() != null && !item.getImageUri().trim().isEmpty()) {
            try {
                holder.binding.ivMaterialImage.setImageURI(Uri.parse(item.getImageUri()));
            } catch (Exception e) {
                holder.binding.ivMaterialImage.setImageResource(R.drawable.ic_material);
            }
        } else {
            holder.binding.ivMaterialImage.setImageResource(R.drawable.ic_material);
        }

        holder.binding.tvMaterialTitle.setText(item.getTitle() != null ? item.getTitle() : "");
        holder.binding.tvMaterialSubtitle.setText(item.getDescription() != null ? item.getDescription() : "");


        List<String> hashtags = parseHashtags(item.getTag());
        if (!hashtags.isEmpty()) {
            holder.binding.chipGroupMaterialTags.setVisibility(View.VISIBLE);
            holder.binding.chipGroupMaterialTags.removeAllViews();

            for (String tag : hashtags) {
                TextView tagView = (TextView) LayoutInflater.from(holder.itemView.getContext())
                        .inflate(R.layout.item_hashtag, holder.binding.chipGroupMaterialTags, false);
                tagView.setText(holder.itemView.getContext().getString(R.string.tag_hash_format, tag));
                holder.binding.chipGroupMaterialTags.addView(tagView);
            }
        } else {
            holder.binding.chipGroupMaterialTags.setVisibility(View.GONE);
        }

        if (showSettings) {
            holder.binding.btnSettings.setVisibility(View.VISIBLE);
            holder.binding.btnSettings.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onSettingsClick(item);
                }
            });
        } else {
            holder.binding.btnSettings.setVisibility(View.GONE);
        }

        if (showDelete) {
            holder.binding.btnDelete.setVisibility(View.VISIBLE);
            holder.binding.btnDelete.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onDeleteClick(item);
                }
            });
        } else {
            holder.binding.btnDelete.setVisibility(View.GONE);
        }

        if (showCheckBox) {
            holder.binding.checkBox.setVisibility(View.VISIBLE);
            holder.binding.checkBox.setChecked(selectedPositions.contains(position));
            holder.itemView.setOnClickListener(v -> {
                if (selectedPositions.contains(position)) {
                    selectedPositions.remove(position);
                } else {
                    selectedPositions.add(position);
                }
                notifyItemChanged(position);
            });
        } else {
            holder.binding.checkBox.setVisibility(View.GONE);
            holder.itemView.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onCardClick(item);
                }
            });
        }
    }

    private List<String> parseHashtags(String tagString) {
        List<String> tags = new ArrayList<>();
        if (tagString == null || tagString.trim().isEmpty()) return tags;

        String[] parts = tagString.split("#|\\s+");
        for (String p : parts) {
            String clean = p.replace("#", "").trim();
            if (!clean.isEmpty() && !tags.contains(clean)) {
                tags.add(clean);
            }
        }
        return tags;
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public List<Material> getSelectedItems() {
        List<Material> selected = new ArrayList<>();
        for (Integer pos : selectedPositions) {
            if (pos >= 0 && pos < items.size()) {
                Material m = items.get(pos);
                if (m != null) {
                    selected.add(m);
                }
            }
        }
        return selected;
    }
}
