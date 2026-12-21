package com.example.DIYRestApi.repository;

import com.example.DIYRestApi.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByOrderByIdAsc();

    @Query("SELECT DISTINCT c FROM Category c JOIN c.materials m ORDER BY c.id ASC")
    List<Category> findCategoriesWithMaterials();

    Category findByName(String name);
}
