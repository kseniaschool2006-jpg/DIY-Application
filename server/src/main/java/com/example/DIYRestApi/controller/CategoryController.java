package com.example.DIYRestApi.controller;

import com.example.DIYRestApi.entity.Category;
import com.example.DIYRestApi.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryRepository repository;

    @GetMapping
    public List<Category> getAll() {
        return repository.findAllByOrderByIdAsc();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Category> getById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Category create(@RequestBody Category category) {
        return repository.save(category);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Category> update(@PathVariable Long id, @RequestBody Category category) {
        return repository.findById(id).map(existing -> {
            existing.setName(category.getName());
            return ResponseEntity.ok(repository.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        Category category = repository.findById(id).orElse(null);
        if (category == null) return ResponseEntity.notFound().build();


        if (!category.getMaterials().isEmpty()) {
            return ResponseEntity.badRequest().body("Нельзя удалить категорию, пока к ней привязаны материалы");
        }
        repository.delete(category);
        return ResponseEntity.ok().build();
    }


    @GetMapping("/with-materials")
    public List<Category> getCategoriesWithMaterials() {
        return repository.findCategoriesWithMaterials();
    }
}
