package com.example.DIYRestApi.controller;

import com.example.DIYRestApi.entity.*;
import com.example.DIYRestApi.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MaterialRepository materialRepository;


    @Autowired
    private InstructionRepository instructionRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private HashtagRepository hashtagRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;



    @GetMapping("/by-username/{username}")
    public ResponseEntity<?> getUserByUsername(@PathVariable String username,   @RequestParam(required = false) Long viewerId) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        if (viewerId != null) {
            user.setSubscribed(subscriptionRepository.isSubscribed(viewerId, user.getId()));
        }

        return ResponseEntity.ok(user);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<?> getUserById(@PathVariable Long userId, @RequestParam(required = false) Long viewerId) {
        return userRepository.findById(userId)
                .map(user -> {
                    if (viewerId != null) {
                        user.setSubscribed(subscriptionRepository.isSubscribed(viewerId, user.getId()));
                    }
                    return ResponseEntity.ok(user);
                })
                .orElse(ResponseEntity.notFound().build());
    }



    @GetMapping("/{userId}/materials")
    public ResponseEntity<?> getUserMaterials(@PathVariable Long userId) {
        return userRepository.findById(userId)
                .map(user -> ResponseEntity.ok(new ArrayList<>(user.getMaterials())))
                .orElse(ResponseEntity.notFound().build());
    }


    @PostMapping("/{userId}/materials")
    public ResponseEntity<?> createMaterialForUser(
            @PathVariable Long userId,
            @RequestBody Material material) {

        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.badRequest().body("Пользователь не найден");
        }


        if (material.getCategories() != null) {
            Set<Category> categories = new HashSet<>();
            for (Category cat : material.getCategories()) {
                if (cat != null) {
                    if (cat.getId() != null) {
                        categoryRepository.findById(cat.getId()).ifPresent(categories::add);
                    } else if (cat.getName() != null && !cat.getName().trim().isEmpty()) {
                        Category existing = categoryRepository.findByName(cat.getName().trim());
                        if (existing != null) {
                            categories.add(existing);
                        } else {
                            categories.add(categoryRepository.save(cat));
                        }
                    }
                }
            }
            material.setCategories(categories);
        }


        if (material.getHashtags() != null) {
            Set<Hashtag> hashtags = new HashSet<>();
            for (Hashtag tag : material.getHashtags()) {
                if (tag != null && tag.getName() != null && !tag.getName().trim().isEmpty()) {
                    Hashtag existing = hashtagRepository.findByName(tag.getName().trim());
                    if (existing != null) {
                        hashtags.add(existing);
                    } else {
                        hashtags.add(hashtagRepository.save(tag));
                    }
                }
            }
            material.setHashtags(hashtags);
        }


        Material saved = materialRepository.save(material);


        user.getMaterials().add(saved);
        userRepository.save(user);

        return ResponseEntity.ok(saved);
    }

    @PostMapping("/{userId}/materials/{materialId}")
    public ResponseEntity<?> addMaterialToUser(@PathVariable Long userId, @PathVariable Long materialId) {
        User user = userRepository.findById(userId).orElse(null);
        Material material = materialRepository.findById(materialId).orElse(null);

        if (user == null) return ResponseEntity.badRequest().body("Пользователь не найден");
        if (material == null) return ResponseEntity.badRequest().body("Материал не найден");

        user.getMaterials().add(material);
        userRepository.save(user);

        return ResponseEntity.ok("Материал добавлен пользователю");
    }

    @DeleteMapping("/{userId}/materials/{materialId}")
    public ResponseEntity<?> removeMaterialFromUser(@PathVariable Long userId, @PathVariable Long materialId) {
        User user = userRepository.findById(userId).orElse(null);
        Material material = materialRepository.findById(materialId).orElse(null);

        if (user == null) return ResponseEntity.badRequest().body("Пользователь не найден");
        if (material == null) return ResponseEntity.badRequest().body("Материал не найден");

        user.getMaterials().remove(material);
        userRepository.save(user);

        return ResponseEntity.ok("Материал удалён у пользователя");
    }

    @GetMapping("/{userId}/instructions")
    public ResponseEntity<?> getUserInstructions(@PathVariable Long userId) {
        return userRepository.findById(userId)
                .map(user -> ResponseEntity.ok(new ArrayList<>(user.getInstructions())))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{userId}/instructions")
    public ResponseEntity<?> createInstructionForUser(
            @PathVariable Long userId,
            @RequestBody Instruction instruction) {

        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.badRequest().body("Пользователь не найден");
        }

        if (instruction.getCategories() != null) {
            Set<Category> categories = new HashSet<>();
            for (Category cat : instruction.getCategories()) {
                if (cat != null) {
                    if (cat.getId() != null) {
                        categoryRepository.findById(cat.getId()).ifPresent(categories::add);
                    } else if (cat.getName() != null && !cat.getName().trim().isEmpty()) {
                        Category existing = categoryRepository.findByName(cat.getName().trim());
                        if (existing != null) {
                            categories.add(existing);
                        } else {
                            categories.add(categoryRepository.save(cat));
                        }
                    }
                }
            }
            instruction.setCategories(categories);
        }

        if (instruction.getHashtags() != null) {
            Set<Hashtag> hashtags = new HashSet<>();
            for (Hashtag tag : instruction.getHashtags()) {
                if (tag != null && tag.getName() != null && !tag.getName().trim().isEmpty()) {
                    Hashtag existing = hashtagRepository.findByName(tag.getName().trim());
                    if (existing != null) {
                        hashtags.add(existing);
                    } else {
                        hashtags.add(hashtagRepository.save(tag));
                    }
                }
            }
            instruction.setHashtags(hashtags);
        }

        if (instruction.getMaterials() != null) {
            Set<Material> materials = new HashSet<>();
            for (Material mat : instruction.getMaterials()) {
                if (mat != null) {
                    if (mat.getId() != null) {
                        materialRepository.findById(mat.getId()).ifPresent(materials::add);
                    } else {
                        Material savedMat = materialRepository.save(mat);
                        materials.add(savedMat);
                    }
                }
            }
            instruction.setMaterials(materials);
        }


        if (instruction.getSteps() != null) {
            for (InstructionStep step : instruction.getSteps()) {
                step.setInstruction(instruction);
            }
        }

        Instruction saved = instructionRepository.save(instruction);
        user.getInstructions().add(saved);
        userRepository.save(user);

        return ResponseEntity.ok(saved);
    }


    @PostMapping("/{userId}/instructions/{instructionId}")
    public ResponseEntity<?> addInstructionToUser(@PathVariable Long userId, @PathVariable Long instructionId) {
        User user = userRepository.findById(userId).orElse(null);
        Instruction instruction = instructionRepository.findById(instructionId).orElse(null);

        if (user == null) return ResponseEntity.badRequest().body("Пользователь не найден");
        if (instruction == null) return ResponseEntity.badRequest().body("Инструкция не найдена");

        user.getInstructions().add(instruction);
        userRepository.save(user);

        return ResponseEntity.ok("Инструкция добавлена пользователю");
    }



    @GetMapping("/{userId}/materials/by-category/{categoryId}")
    public ResponseEntity<?> getUserMaterialsByCategory(
            @PathVariable Long userId,
            @PathVariable Long categoryId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.badRequest().body("Пользователь не найден");
        }
        return ResponseEntity.ok(materialRepository.findByUserIdAndCategoryId(userId, categoryId));
    }

    @GetMapping("/{userId}/categories/with-materials")
    public ResponseEntity<?> getUserCategoriesWithMaterials(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.badRequest().body("Пользователь не найден");
        }
        Set<Category> categories = new HashSet<>();
        for (Material m : user.getMaterials()) {
            if (m != null && m.getCategories() != null) {
                categories.addAll(m.getCategories());
            }
        }
        return ResponseEntity.ok(new ArrayList<>(categories));
    }


    // Anastasiya

    @PutMapping("/{userId}")
    public ResponseEntity<?> updateUser(@PathVariable Long userId, @RequestBody User updated) {
        return userRepository.findById(userId).map(user -> {
            if (updated.getUsername() != null && !updated.getUsername().trim().isEmpty()) {
                String cleanUsername = updated.getUsername().trim().replace("@", "");
                User existing = userRepository.findByUsername(cleanUsername);
                if (existing != null && !existing.getId().equals(userId)) {
                    return ResponseEntity.badRequest().body("Имя пользователя уже занято");
                }
                user.setUsername(cleanUsername);
            }
            if (updated.getDisplayName() != null) user.setDisplayName(updated.getDisplayName());
            if (updated.getDescription() != null) user.setDescription(updated.getDescription());
            if (updated.getPhotoUri() != null) user.setPhotoUri(updated.getPhotoUri());
            return ResponseEntity.ok(userRepository.save(user));
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{userId}/albums")
    public ResponseEntity<?> getUserAlbums(@PathVariable Long userId) {
        return userRepository.findById(userId)
                .map(user -> ResponseEntity.ok(user.getAlbums()))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{userId}/instructions/{instructionId}")
    public ResponseEntity<?> updateInstruction(
            @PathVariable Long userId,
            @PathVariable Long instructionId,
            @RequestBody Instruction updated) {

        User user = userRepository.findById(userId).orElse(null);
        Instruction instruction = instructionRepository.findById(instructionId).orElse(null);

        if (user == null) return ResponseEntity.badRequest().body("Пользователь не найден");
        if (instruction == null) return ResponseEntity.badRequest().body("Инструкция не найдена");
        if (!user.getInstructions().contains(instruction)) {
            return ResponseEntity.badRequest().body("Инструкция не принадлежит пользователю");
        }

        instruction.setTitle(updated.getTitle());
        instruction.setDescription(updated.getDescription());
        instruction.setImageUri(updated.getImageUri());
        instruction.setTimeToComplete(updated.getTimeToComplete());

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
    }

    @DeleteMapping("/{userId}/instructions/{instructionId}")
    public ResponseEntity<?> deleteInstruction(
            @PathVariable Long userId,
            @PathVariable Long instructionId) {

        User user = userRepository.findById(userId).orElse(null);
        Instruction instruction = instructionRepository.findById(instructionId).orElse(null);

        if (user == null) return ResponseEntity.badRequest().body("Пользователь не найден");
        if (instruction == null) return ResponseEntity.badRequest().body("Инструкция не найдена");

        user.getInstructions().remove(instruction);
        userRepository.save(user);
        instructionRepository.delete(instruction);
        return ResponseEntity.ok("Инструкция удалена");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String login = body.get("login");
        if (login == null || login.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Введите почту или телефон");
        }

        login = login.trim();
        boolean isEmail = login.contains("@");
        String value = isEmail
                ? login.toLowerCase()
                : login.replaceAll("[^0-9+]", "");

        User user = isEmail
                ? userRepository.findByEmail(value)
                : userRepository.findByPhone(value);

        if (user == null) {
            user = new User();
            if (isEmail) user.setEmail(value); else user.setPhone(value);

            user = userRepository.save(user);
            String name = "user" + user.getId();
            user.setUsername(name);
            user.setDisplayName(name);
            user = userRepository.save(user);
        }

        return ResponseEntity.ok(user);
    }

}
