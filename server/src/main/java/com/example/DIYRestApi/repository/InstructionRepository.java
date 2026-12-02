package com.example.DIYRestApi.repository;

import com.example.DIYRestApi.entity.Category;
import com.example.DIYRestApi.entity.Instruction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InstructionRepository extends JpaRepository<Instruction, Long> {
}
