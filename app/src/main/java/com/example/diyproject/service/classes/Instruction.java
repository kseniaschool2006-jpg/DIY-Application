package com.example.diyproject.service.classes;


import java.io.Serializable;
import java.util.List;

public class Instruction implements Serializable {
    private Long id;
    private String title;
    private String description;
    private String imageUri;
    private List<Category> categories;
    private List<Hashtag> hashtags;
    private List<Material> materials;
    private Boolean commentsDisabled;
    private String timeToComplete;
    private List<InstructionStep> steps;

    private Long authorId;
    private String authorName;
    private String authorPhotoUri;

    public Instruction() {}

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }

    public List<Category> getCategories() { return categories; }
    public void setCategories(List<Category> categories) { this.categories = categories; }

    public List<Hashtag> getHashtags() { return hashtags; }
    public void setHashtags(List<Hashtag> hashtags) { this.hashtags = hashtags; }

    public List<Material> getMaterials() { return materials; }
    public void setMaterials(List<Material> materials) { this.materials = materials; }

    public Boolean getCommentsDisabled() { return commentsDisabled; }
    public void setCommentsDisabled(Boolean commentsDisabled) { this.commentsDisabled = commentsDisabled; }

    public String getTimeToComplete() {
        return timeToComplete;
    }

    public void setTimeToComplete(String timeToComplete) {
        this.timeToComplete = timeToComplete;
    }

    public List<InstructionStep> getSteps() { return steps; }
    public void setSteps(List<InstructionStep> steps) { this.steps = steps; }

    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getAuthorPhotoUri() { return authorPhotoUri; }
    public void setAuthorPhotoUri(String authorPhotoUri) { this.authorPhotoUri = authorPhotoUri; }
}
