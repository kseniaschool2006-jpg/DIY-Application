package com.example.diyproject.service.classes;

import com.example.diyproject.R;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Material implements Serializable {
    private Long id;
    private String title;
    private String description;
    private String imageUri;
    private boolean inStock;
    private List<Category> categories;
    private List<Hashtag> hashtags;

    public Material() {}

    public Material(String title, boolean inStock) {
        this.title = title;
        this.inStock = inStock;
    }

    public Material(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public Material(String title, String description, String tag) {
        this.title = title;
        this.description = description;
        setTag(tag);
    }

    public Material(String title, String description, String tag, String imageUri) {
        this.title = title;
        this.description = description;
        this.imageUri = imageUri;
        setTag(tag);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getName() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }

    public boolean isInStock() {
        return inStock;
    }

    public void setInStock(boolean inStock) {
        this.inStock = inStock;
    }

    public int getIconRes() {
        return R.drawable.ic_material;
    }

    public List<Category> getCategories() {
        return categories;
    }

    public void setCategories(List<Category> categories) {
        this.categories = categories;
    }

    public List<Hashtag> getHashtags() {
        return hashtags;
    }

    public void setHashtags(List<Hashtag> hashtags) {
        this.hashtags = hashtags;
    }

    public String getTag() {
        if (hashtags == null || hashtags.isEmpty()) return null;
        StringBuilder sb = new StringBuilder();
        for (Hashtag h : hashtags) {
            if (h != null && h.getName() != null && !h.getName().trim().isEmpty()) {
                if (sb.length() > 0) sb.append(" ");
                sb.append("#").append(h.getName().replace("#", "").trim());
            }
        }
        return sb.length() > 0 ? sb.toString() : null;
    }

    public void setTag(String tagString) {
        if (tagString == null || tagString.trim().isEmpty()) {
            this.hashtags = null;
            return;
        }
        this.hashtags = new ArrayList<>();
        String[] parts = tagString.split("#|\\s+");
        for (String p : parts) {
            String clean = p.replace("#", "").trim();
            if (!clean.isEmpty()) {
                Hashtag h = new Hashtag();
                h.setName(clean);
                this.hashtags.add(h);
            }
        }
    }
}
