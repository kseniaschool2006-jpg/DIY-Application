package com.example.diyproject.model;

public class AlbumInstructionItem {

    public long id;
    public String title;
    public int imageResId;
    public String imageUri;

    public AlbumInstructionItem(long id, String title, String imageUri) {
        this.id = id;
        this.title = title;
        this.imageUri = imageUri;
    }

    public AlbumInstructionItem(long id, String title, int imageResId) {
        this.id = id;
        this.title = title;
        this.imageResId = imageResId;
    }
}
