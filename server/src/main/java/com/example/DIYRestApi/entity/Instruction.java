package com.example.DIYRestApi.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "instructions")
public class Instruction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    private String imageUri;


    @ManyToMany
    @JoinTable(name = "instruction_categories",
            joinColumns = @JoinColumn(name = "instruction_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id"))
    @OrderBy("id ASC")
    private Set<Category> categories = new HashSet<>();


    @ManyToMany
    @JoinTable(name = "instruction_hashtags",
            joinColumns = @JoinColumn(name = "instruction_id"),
            inverseJoinColumns = @JoinColumn(name = "hashtag_id"))
    @OrderBy("id ASC")
    private Set<Hashtag> hashtags = new HashSet<>();


    @ManyToMany
    @JoinTable(name = "instruction_materials",
            joinColumns = @JoinColumn(name = "instruction_id"),
            inverseJoinColumns = @JoinColumn(name = "material_id"))
    @OrderBy("id ASC")
    private Set<Material> materials = new HashSet<>();

    private Boolean commentsDisabled = false;
    @Column(length = 50)
    private String timeToComplete;


    @OneToMany(mappedBy = "instruction", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    @OrderBy("stepNumber ASC, id ASC")
    private Set<InstructionStep> steps = new HashSet<>();


    @ManyToMany(mappedBy = "instructions")
    @JsonIgnore
    @OrderBy("id ASC")
    private Set<User> users = new HashSet<>();

    // Обратная связь с альбомами - СКРЫТА (если есть)
    @ManyToMany(mappedBy = "instructions")
    @JsonIgnore
    @OrderBy("id ASC")
    private Set<Album> albums = new HashSet<>();

    @Transient
    private Long authorId;
    @Transient
    private String authorName;
    @Transient
    private String authorPhotoUri;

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

    public Set<Category> getCategories() {
        return categories;
    }

    public void setCategories(Set<Category> categories) {
        this.categories = categories;
    }

    public Set<Hashtag> getHashtags() {
        return hashtags;
    }

    public void setHashtags(Set<Hashtag> hashtags) {
        this.hashtags = hashtags;
    }

    public Set<Material> getMaterials() {
        return materials;
    }

    public void setMaterials(Set<Material> materials) {
        this.materials = materials;
    }

    public Boolean getCommentsDisabled() {
        return commentsDisabled;
    }

    public void setCommentsDisabled(Boolean commentsDisabled) {
        this.commentsDisabled = commentsDisabled;
    }

    public Set<Album> getAlbums() {
        return albums;
    }

    public void setAlbums(Set<Album> albums) {
        this.albums = albums;
    }

    public Set<User> getUsers() {
        return users;
    }

    public void setUsers(Set<User> users) {
        this.users = users;
    }

    public String getTimeToComplete() {
        return timeToComplete;
    }

    public void setTimeToComplete(String timeToComplete) {
        this.timeToComplete = timeToComplete;
    }

    public Set<InstructionStep> getSteps() {
        return steps;
    }

    public void setSteps(Set<InstructionStep> steps) {
        this.steps = steps;
    }

    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getAuthorPhotoUri() { return authorPhotoUri; }
    public void setAuthorPhotoUri(String authorPhotoUri) { this.authorPhotoUri = authorPhotoUri; }
}
