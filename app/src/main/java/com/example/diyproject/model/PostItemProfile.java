package com.example.diyproject.model;

public class PostItemProfile {
    public long id;
    public int imageResId;
    public String imageUri;

    public PostItemProfile(long id, int imageResId) {
        this.id = id;
        this.imageResId = imageResId;
    }

    public PostItemProfile(long id, String imageUri) {
        this.id = id;
        this.imageUri = imageUri;
    }

    public long getId() {
        return id;
    }

    public int getImageResId() {
        return imageResId;
    }

    public String getImageUri() {
        return imageUri;
    }
}
