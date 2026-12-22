package com.example.DIYRestApi.controller;

import com.example.DIYRestApi.entity.*;
import com.example.DIYRestApi.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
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
        return instructionRepository.findAllByOrderByIdAsc();
    }

    @GetMapping("/search")
    public List<Instruction> search(@RequestParam("query") String query) {
        return instructionRepository.search(query.trim());
    }

    //Anastasiya

    @Transactional(readOnly = true)
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return instructionRepository.findById(id)
                .map(instruction -> {
                    if (instruction.getUsers() != null && !instruction.getUsers().isEmpty()) {
                        User author = instruction.getUsers().iterator().next();
                        instruction.setAuthorId(author.getId());
                        instruction.setAuthorName(author.getDisplayName() != null
                                ? author.getDisplayName()
                                : author.getUsername());
                        instruction.setAuthorPhotoUri(author.getPhotoUri());
                    }
                    return ResponseEntity.ok(instruction);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @Transactional
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Instruction updated) {
        return instructionRepository.findById(id).map(instruction -> {
            instruction.setTitle(updated.getTitle());
            instruction.setDescription(updated.getDescription());
            instruction.setImageUri(updated.getImageUri());
            instruction.setTimeToComplete(updated.getTimeToComplete());
            instruction.setCommentsDisabled(updated.getCommentsDisabled());
            if (updated.getCategories() != null) {
                instruction.getCategories().clear();
                Set<Category> categories = new HashSet<>();
                for (Category cat : updated.getCategories()) {
                    categoryRepository.findById(cat.getId()).ifPresent(categories::add);
                }
                instruction.getCategories().addAll(categories);
            }

            if (updated.getHashtags() != null) {
                instruction.getHashtags().clear();
                Set<Hashtag> hashtags = new HashSet<>();
                for (Hashtag tag : updated.getHashtags()) {
                    Hashtag existing = hashtagRepository.findByName(tag.getName());
                    if (existing != null) {
                        hashtags.add(existing);
                    } else {
                        hashtags.add(hashtagRepository.save(tag));
                    }
                }
                instruction.getHashtags().addAll(hashtags);
            }

            if (updated.getMaterials() != null) {
                instruction.getMaterials().clear();
                Set<Material> materials = new HashSet<>();
                for (Material mat : updated.getMaterials()) {
                    materialRepository.findById(mat.getId()).ifPresent(materials::add);
                }
                instruction.getMaterials().addAll(materials);
            }

            if (updated.getSteps() != null) {
                java.util.Map<Long, InstructionStep> existingSteps = new java.util.HashMap<>();
                for (InstructionStep step : instruction.getSteps()) {
                    existingSteps.put(step.getId(), step);
                }

                java.util.Set<Long> incomingIds = new java.util.HashSet<>();

                for (InstructionStep incoming : updated.getSteps()) {
                    if (incoming.getId() != null && existingSteps.containsKey(incoming.getId())) {

                        InstructionStep step = existingSteps.get(incoming.getId());
                        step.setStepNumber(incoming.getStepNumber());
                        step.setTitle(incoming.getTitle());
                        step.setDescription(incoming.getDescription());
                        step.setImageUri(incoming.getImageUri());
                        incomingIds.add(incoming.getId());
                    } else {

                        InstructionStep newStep = new InstructionStep();
                        newStep.setStepNumber(incoming.getStepNumber());
                        newStep.setTitle(incoming.getTitle());
                        newStep.setDescription(incoming.getDescription());
                        newStep.setImageUri(incoming.getImageUri());
                        newStep.setInstruction(instruction);
                        instruction.getSteps().add(newStep);
                    }
                }

                instruction.getSteps().removeIf(step ->
                        step.getId() != null && !incomingIds.contains(step.getId())
                );
            }
            return ResponseEntity.ok(instructionRepository.save(instruction));
        }).orElse(ResponseEntity.notFound().build());
    }

    @Transactional
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        System.out.println("DeleteInstruction: server delete id=" + id);

        Instruction instruction = instructionRepository.findById(id).orElse(null);
        if (instruction == null) {
            return ResponseEntity.notFound().build();
        }

        for (User user : new HashSet<>(instruction.getUsers())) {
            user.getInstructions().remove(instruction);
        }

        for (Album album : new HashSet<>(instruction.getAlbums())) {
            album.getInstructions().remove(instruction);
        }

        instruction.getCategories().clear();
        instruction.getHashtags().clear();
        instruction.getMaterials().clear();

        instruction.getSteps().clear();

        instructionRepository.save(instruction);
        instructionRepository.delete(instruction);

        return ResponseEntity.ok().build();
    }
}