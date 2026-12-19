package com.example.DIYRestApi.repository;

import com.example.DIYRestApi.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    @Query("SELECT DISTINCT c FROM Category c JOIN c.materials m")
    List<Category> findCategoriesWithMaterials();

    Category findByName(String name);
}
