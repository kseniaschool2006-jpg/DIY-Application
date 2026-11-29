package com.example.DIYRestApi.repository;

import com.example.DIYRestApi.entity.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {
    Optional<Material> findByTitleAndDescription(String title, String description);
}