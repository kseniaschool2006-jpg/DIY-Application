package com.example.DIYRestApi.controller;

import com.example.DIYRestApi.entity.Category;
import com.example.DIYRestApi.entity.Hashtag;
import com.example.DIYRestApi.entity.Material;
import com.example.DIYRestApi.repository.CategoryRepository;
import com.example.DIYRestApi.repository.HashtagRepository;
import com.example.DIYRestApi.repository.MaterialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/api/materials")
public class MaterialController {

    @Autowired
    private MaterialRepository materialRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private HashtagRepository hashtagRepository;

    @GetMapping
    public List<Material> getAll() {
        return materialRepository.findAllByOrderByIdAsc();
    }


    @GetMapping("/{id}")
    public ResponseEntity<Material> getById(@PathVariable Long id) {
        return materialRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }


    @PostMapping
    public ResponseEntity<?> create(@RequestBody Material material) {

        Optional<Material> existing = materialRepository.findByTitleAndDescription(
                material.getTitle(), material.getDescription());
        if (existing.isPresent()) {
            return ResponseEntity.badRequest().body("Материал с таким названием и описанием уже существует");
        }

        if (material.getCategories() != null) {
            Set<Category> categories = new HashSet<>();
            for (Category cat : material.getCategories()) {
                Optional<Category> categoryOpt = categoryRepository.findById(cat.getId());
                if (categoryOpt.isPresent()) {
                    categories.add(categoryOpt.get());
                }
            }
            material.setCategories(categories);
        }


        if (material.getHashtags() != null) {
            Set<Hashtag> hashtags = new HashSet<>();
            for (Hashtag tag : material.getHashtags()) {
                Hashtag existinghash = hashtagRepository.findByName(tag.getName());
                if (existinghash != null) {
                    hashtags.add(existinghash);
                } else {
                    hashtags.add(hashtagRepository.save(tag));
                }
            }
            material.setHashtags(hashtags);
        }
        return ResponseEntity.ok(materialRepository.save(material));
    }


    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Material updated) {
        Optional<Material> duplicate = materialRepository.findByTitleAndDescription(
                updated.getTitle(), updated.getDescription());
        if (duplicate.isPresent() && !duplicate.get().getId().equals(id)) {
            return ResponseEntity.badRequest().body("Материал с таким названием и описанием уже существует");
        }

        return materialRepository.findById(id).map(material -> {
            material.setTitle(updated.getTitle());
            material.setDescription(updated.getDescription());
            material.setImageUri(updated.getImageUri());

            if (updated.getCategories() != null) {
                Set<Category> categories = new HashSet<>();
                for (Category cat : updated.getCategories()) {
                    Optional<Category> categoryOpt = categoryRepository.findById(cat.getId());
                    if (categoryOpt.isPresent()) {
                        categories.add(categoryOpt.get());
                    }
                }
                material.setCategories(categories);
            }


            if (updated.getHashtags() != null) {
                Set<Hashtag> hashtags = new HashSet<>();
                for (Hashtag tag : updated.getHashtags()) {
                    Hashtag existing = hashtagRepository.findByName(tag.getName());
                    if (existing != null) {
                        hashtags.add(existing);
                    } else {
                        hashtags.add(hashtagRepository.save(tag));
                    }
                }
                material.setHashtags(hashtags);
            }

            return ResponseEntity.ok(materialRepository.save(material));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        Material material = materialRepository.findById(id).orElse(null);
        if (material == null) return ResponseEntity.notFound().build();

        if (!material.getCategories().isEmpty()) {
            return ResponseEntity.badRequest().body("Нельзя удалить материал, пока он привязан к категориям");
        }
        materialRepository.delete(material);
        return ResponseEntity.ok().build();
    }




    @GetMapping("/search")
    public List<Material> search(@RequestParam("query") String query) {
        if (query == null || query.trim().isEmpty()) {
            return materialRepository.findAllByOrderByIdAsc();
        }
        return materialRepository.searchByTitleDescriptionOrHashtag(query.trim());
    }

    @GetMapping("/by-category/{categoryId}")
    public List<Material> getByCategory(@PathVariable Long categoryId) {
        return materialRepository.findByCategories_IdOrderByIdAsc(categoryId);
    }
}