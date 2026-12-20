package com.example.DIYRestApi.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "materials")
public class Material {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(length = 400)
    private String description;

    private String imageUri;




    @ManyToMany
    @JoinTable(
            name = "material_categories",
            joinColumns = @JoinColumn(name = "material_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    @OrderBy("id ASC")
    private Set<Category> categories = new HashSet<>();


    @ManyToMany
    @JoinTable(
            name = "material_hashtags",
            joinColumns = @JoinColumn(name = "material_id"),
            inverseJoinColumns = @JoinColumn(name = "hashtag_id")
    )
    @OrderBy("id ASC")
    private Set<Hashtag> hashtags = new HashSet<>();

    @ManyToMany(mappedBy = "materials")
    @JsonIgnore
    @OrderBy("id ASC")
    private Set<User> users = new HashSet<>();


    @ManyToMany(mappedBy = "materials")
    @JsonIgnore
    @OrderBy("id ASC")
    private Set<Instruction> instructions = new HashSet<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }

    public Set<Category> getCategories() { return categories;}

    public void setCategories(Set<Category> categories) {this.categories = categories;}

    public Set<Hashtag> getHashtags() { return hashtags; }
    public void setHashtags(Set<Hashtag> hashtags) { this.hashtags = hashtags; }

    public Set<User> getUsers() {
        return users;
    }

    public void setUsers(Set<User> users) {
        this.users = users;
    }

    public Set<Instruction> getInstructions() {
        return instructions;
    }

    public void setInstructions(Set<Instruction> instructions) {
        this.instructions = instructions;
    }
}