package com.example.DIYRestApi.repository;

import com.example.DIYRestApi.entity.Instruction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface InstructionRepository extends JpaRepository<Instruction, Long> {

    List<Instruction> findAllByOrderByIdAsc();

    @Query("SELECT DISTINCT i FROM Instruction i " +
            "LEFT JOIN i.categories c LEFT JOIN i.hashtags h " +
            "WHERE LOWER(i.title) LIKE LOWER(CONCAT('%', :q, '%')) " +
            "OR LOWER(i.description) LIKE LOWER(CONCAT('%', :q, '%')) " +
            "OR LOWER(c.name) LIKE LOWER(CONCAT('%', :q, '%')) " +
            "OR LOWER(h.name) LIKE LOWER(CONCAT('%', :q, '%')) " +
            "ORDER BY i.id ASC")
    List<Instruction> search(@Param("q") String q);
}
