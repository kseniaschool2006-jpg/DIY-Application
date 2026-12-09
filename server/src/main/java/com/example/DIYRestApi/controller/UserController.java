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



    @GetMapping("/by-username/{username}")
    public ResponseEntity<?> getUserByUsername(@PathVariable String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(user);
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
                categoryRepository.findById(cat.getId()).ifPresent(categories::add);
            }
            material.setCategories(categories);
        }


        if (material.getHashtags() != null) {
            Set<Hashtag> hashtags = new HashSet<>();
            for (Hashtag tag : material.getHashtags()) {
                Hashtag existing = hashtagRepository.findByName(tag.getName());
                if (existing != null) {
                    hashtags.add(existing);
                } else {
                    hashtags.add(hashtagRepository.save(tag));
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

    @DeleteMapping("/{userId}/instructions/{instructionId}")
    public ResponseEntity<?> removeInstructionFromUser(@PathVariable Long userId, @PathVariable Long instructionId) {
        User user = userRepository.findById(userId).orElse(null);
        Instruction instruction = instructionRepository.findById(instructionId).orElse(null);

        if (user == null) return ResponseEntity.badRequest().body("Пользователь не найден");
        if (instruction == null) return ResponseEntity.badRequest().body("Инструкция не найдена");

        user.getInstructions().remove(instruction);
        userRepository.save(user);

        return ResponseEntity.ok("Инструкция удалена у пользователя");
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
