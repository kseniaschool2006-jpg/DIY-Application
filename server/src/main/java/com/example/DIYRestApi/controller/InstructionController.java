package com.example.DIYRestApi.controller;

import com.example.DIYRestApi.entity.*;
import com.example.DIYRestApi.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/instructions")
public class InstructionController {

    @Autowired
    private InstructionRepository instructionRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private HashtagRepository hashtagRepository;

    @Autowired
    private MaterialRepository materialRepository;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Instruction instruction) {

        if (instruction.getSteps() != null) {
            for (InstructionStep step : instruction.getSteps()) {
                step.setInstruction(instruction);
            }
        }

        if (instruction.getCategories() != null) {
            Set<Category> categories = new HashSet<>();
            for (Category cat : instruction.getCategories()) {
                categoryRepository.findById(cat.getId()).ifPresent(categories::add);
            }
            instruction.setCategories(categories);
        }

        if (instruction.getHashtags() != null) {
            Set<Hashtag> hashtags = new HashSet<>();
            for (Hashtag tag : instruction.getHashtags()) {
                Hashtag existing = hashtagRepository.findByName(tag.getName());
                if (existing != null) {
                    hashtags.add(existing);
                } else {
                    hashtags.add(hashtagRepository.save(tag));
                }
            }
            instruction.setHashtags(hashtags);
        }

        if (instruction.getMaterials() != null) {
            Set<Material> materials = new HashSet<>();
            for (Material mat : instruction.getMaterials()) {
                materialRepository.findById(mat.getId()).ifPresent(materials::add);
            }
            instruction.setMaterials(materials);
        }

        Instruction saved = instructionRepository.save(instruction);
        return ResponseEntity.ok(saved);
    }

    @GetMapping
    public List<Instruction> getAll() {
        return instructionRepository.findAll();
    }
    @GetMapping("/search")
    public List<Instruction> search(@RequestParam("query") String query) {
        return instructionRepository.search(query.trim());
    }
}