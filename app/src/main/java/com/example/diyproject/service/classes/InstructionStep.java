package com.example.diyproject.service.classes;

import android.net.Uri;

import java.io.Serializable;

public class InstructionStep implements Serializable {
    private Long id;
    private Integer stepNumber;
    private String title;
    private String description;
    private String imageUri;

    public InstructionStep() {}

    public InstructionStep(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public InstructionStep(String title, String description, String imageUri) {
        this.title = title;
        this.description = description;
        this.imageUri = imageUri;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getStepNumber() { return stepNumber; }
    public void setStepNumber(Integer stepNumber) { this.stepNumber = stepNumber; }

    public String getTitle() { return title != null ? title : ""; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description != null ? description : ""; }
    public void setDescription(String description) { this.description = description; }

    public String getSubtitle() { return getDescription(); }
    public void setSubtitle(String subtitle) { setDescription(subtitle); }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }

    public Uri getImageUriParsed() {
        return imageUri != null && !imageUri.isEmpty() ? Uri.parse(imageUri) : null;
    }

    public void setImageUriParsed(Uri uri) {
        this.imageUri = uri != null ? uri.toString() : null;
    }
}
