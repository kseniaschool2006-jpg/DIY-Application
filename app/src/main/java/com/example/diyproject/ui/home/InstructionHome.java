package com.example.diyproject.ui.home;

public class InstructionHome {

    private final long id;
    private final String title;
    private final int imageRes;
    private final String tags;
    private final String imageUri;

    public InstructionHome(long id, String title, int imageRes) {
        this(id, title, imageRes, "", null);
    }

    public InstructionHome(long id, String title, int imageRes, String tags) {
        this(id, title, imageRes, tags, null);
    }

    public InstructionHome(long id, String title, String imageUri) {
        this(id, title, 0, "", imageUri);
    }

    private InstructionHome(long id, String title, int imageRes, String tags, String imageUri) {
        this.id = id;
        this.title = title;
        this.imageRes = imageRes;
        this.tags = tags;
        this.imageUri = imageUri;
    }

    public long getId() { return id; }
    public String getTitle() { return title; }
    public int getImageRes() { return imageRes; }
    public String getTags() { return tags; }
    public String getImageUri() { return imageUri; }
}