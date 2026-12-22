package com.example.DIYRestApi.controller;

import com.example.DIYRestApi.entity.Album;
import com.example.DIYRestApi.entity.Instruction;
import com.example.DIYRestApi.entity.User;
import com.example.DIYRestApi.repository.AlbumRepository;
import com.example.DIYRestApi.repository.InstructionRepository;
import com.example.DIYRestApi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/albums")
public class AlbumController {

    @Autowired
    private AlbumRepository albumRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private InstructionRepository instructionRepository;

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getAlbumsByUser(@PathVariable Long userId) {
        if (!userRepository.existsById(userId)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(albumRepository.findAlbumByUserIdOrderByIdAsc(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getAlbumById(@PathVariable Long id) {
        return albumRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/user/{userId}")
    public ResponseEntity<?> createAlbum(@PathVariable Long userId, @RequestBody Album album) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.badRequest().body("Пользователь не найден");
        }
        album.setUser(user);
        album.setId(null); // защита от подмены id
        Album saved = albumRepository.save(album);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAlbum(@PathVariable Long id) {
        if (!albumRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        albumRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }



//    // переименновать альбом
//    @PutMapping("/{id}")
//    public ResponseEntity<?> updateAlbum(@PathVariable Long id, @RequestBody Album updated) {
//        return albumRepository.findById(id).map(album -> {
//            if (updated.getName() != null && !updated.getName().trim().isEmpty()) {
//                album.setName(updated.getName().trim());
//            }
//            return ResponseEntity.ok(albumRepository.save(album));
//        }).orElse(ResponseEntity.notFound().build());
//    }

    @PostMapping("/{albumId}/instructions/{instructionId}")
    public ResponseEntity<?> addInstructionToAlbum(
            @PathVariable Long albumId,
            @PathVariable Long instructionId) {

        Album album = albumRepository.findById(albumId).orElse(null);
        Instruction instruction = instructionRepository.findById(instructionId).orElse(null);

        if (album == null) return ResponseEntity.badRequest().body("Альбом не найден");
        if (instruction == null) return ResponseEntity.badRequest().body("Инструкция не найдена");

        album.getInstructions().add(instruction);
        albumRepository.save(album);
        return ResponseEntity.ok("Инструкция добавлена в альбом");
    }

    @DeleteMapping("/{albumId}/instructions/{instructionId}")
    public ResponseEntity<?> removeInstructionFromAlbum(
            @PathVariable Long albumId,
            @PathVariable Long instructionId) {

        Album album = albumRepository.findById(albumId).orElse(null);
        Instruction instruction = instructionRepository.findById(instructionId).orElse(null);

        if (album == null) return ResponseEntity.badRequest().body("Альбом не найден");
        if (instruction == null) return ResponseEntity.badRequest().body("Инструкция не найдена");

        album.getInstructions().remove(instruction);
        albumRepository.save(album);
        return ResponseEntity.ok("Инструкция удалена из альбома");
    }

    @GetMapping("/{albumId}/instructions")
    public ResponseEntity<?> getAlbumInstructions(@PathVariable Long albumId) {
        return albumRepository.findById(albumId)
                .map(album -> ResponseEntity.ok(album.getInstructions()))
                .orElse(ResponseEntity.notFound().build());
    }


}
