package com.example.diyproject.ui.home;

public class InstructionHome {
    private final long id;
    private final String title;
    private final String imageUri;


    public InstructionHome(long id, String title, String imageUri) {
        this.id = id;
        this.title = title;
        this.imageUri = imageUri;
    }

    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getImageUri() { return imageUri; }
}