package com.example.DIYRestApi.repository;

import com.example.DIYRestApi.entity.Hashtag;
import com.example.DIYRestApi.entity.InstructionStep;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InstructionStepRepository extends JpaRepository<InstructionStep, Long> {
}
