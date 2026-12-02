package com.example.DIYRestApi.controller;

import com.example.DIYRestApi.entity.Instruction;
import com.example.DIYRestApi.entity.InstructionStep;
import com.example.DIYRestApi.repository.InstructionRepository;
import com.example.DIYRestApi.repository.InstructionStepRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/steps")
public class InstructionStepController {

    @Autowired
    private InstructionStepRepository stepRepository;

    @Autowired
    private InstructionRepository instructionRepository;

    @GetMapping
    public List<InstructionStep> getAll() {
        return stepRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestParam Long instructionId, @RequestBody InstructionStep step) {
        Instruction instruction = instructionRepository.findById(instructionId).orElse(null);
        if (instruction == null) {
            return ResponseEntity.badRequest().body("Инструкция не найдена");
        }
        step.setInstruction(instruction);
        return ResponseEntity.ok(stepRepository.save(step));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody InstructionStep updated) {
        return stepRepository.findById(id).map(step -> {
            step.setStepNumber(updated.getStepNumber());
            step.setTitle(updated.getTitle());
            step.setDescription(updated.getDescription());
            step.setImageUri(updated.getImageUri());
            return ResponseEntity.ok(stepRepository.save(step));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!stepRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        stepRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
