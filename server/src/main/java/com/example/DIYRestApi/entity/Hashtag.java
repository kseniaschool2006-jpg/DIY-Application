package com.example.DIYRestApi.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "hashtags")
public class Hashtag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;




    @ManyToMany(mappedBy = "hashtags")
    @JsonIgnore
    private Set<Material> materials = new HashSet<>();

    @ManyToMany(mappedBy = "hashtags")
    @JsonIgnore
    private Set<Instruction> instructions = new HashSet<>();


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Set<Material> getMaterials() { return materials; }
    public void setMaterials(Set<Material> materials) { this.materials = materials; }
}
