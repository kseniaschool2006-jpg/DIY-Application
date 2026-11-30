package com.example.diyproject.service.classes;

import java.io.Serializable;
import java.util.List;

public class Album implements Serializable {
    private Long id;
    private String name;
    private List<Instruction> instructions; // Список инструкций в альбоме

    public Album() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<Instruction> getInstructions() { return instructions; }
    public void setInstructions(List<Instruction> instructions) { this.instructions = instructions; }
}
