package com.example.DIYRestApi.repository;

import com.example.DIYRestApi.entity.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {
    Optional<Material> findByTitleAndDescription(String title, String description);

    List<Material> findAllByOrderByIdAsc();

    @Query("SELECT DISTINCT m FROM Material m " +
            "LEFT JOIN m.hashtags h " +
            "WHERE LOWER(m.title) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(m.description) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(h.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "ORDER BY m.id ASC")
    List<Material> searchByTitleDescriptionOrHashtag(@Param("query") String query);

    List<Material> findByCategories_IdOrderByIdAsc(Long categoryId);

    @Query("SELECT m FROM Material m " +
            "JOIN m.users u " +
            "JOIN m.categories c " +
            "WHERE u.id = :userId AND c.id = :categoryId " +
            "ORDER BY m.id ASC")
    List<Material> findByUserIdAndCategoryId(@Param("userId") Long userId, @Param("categoryId") Long categoryId);
}
