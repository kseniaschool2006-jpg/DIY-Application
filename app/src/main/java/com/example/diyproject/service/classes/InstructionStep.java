package com.example.diyproject.service.classes;

import java.io.Serializable;

public class InstructionStep implements Serializable {
    private Long id;
    private Integer stepNumber;
    private String title;
    private String description;
    private String imageUri;

    public InstructionStep() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getStepNumber() { return stepNumber; }
    public void setStepNumber(Integer stepNumber) { this.stepNumber = stepNumber; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }
}
