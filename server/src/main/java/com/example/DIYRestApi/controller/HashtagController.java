package com.example.DIYRestApi.controller;

import com.example.DIYRestApi.entity.Hashtag;
import com.example.DIYRestApi.repository.HashtagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hashtags")
public class HashtagController {

    @Autowired
    private HashtagRepository repository;

    @GetMapping
    public List<Hashtag> getAll() {
        return repository.findAllByOrderByIdAsc();
    }

    @PostMapping
    public Hashtag create(@RequestBody Hashtag hashtag) {

        Hashtag existing = repository.findByName(hashtag.getName());
        if (existing != null) return existing;
        return repository.save(hashtag);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        Hashtag hashtag = repository.findById(id).orElse(null);
        if (hashtag == null) return ResponseEntity.notFound().build();

        if (!hashtag.getMaterials().isEmpty()) {
            return ResponseEntity.badRequest().body("Нельзя удалить хештег, пока он используется в материалах");
        }
        repository.delete(hashtag);
        return ResponseEntity.ok().build();
    }


    @GetMapping("/search")
    public List<Hashtag> search(@RequestParam("query") String query) {
        if (query == null || query.trim().isEmpty()) {
            return repository.findAllByOrderByNameAsc();
        }
        return repository.findByNameContainingIgnoreCase(query.trim());
    }
}
