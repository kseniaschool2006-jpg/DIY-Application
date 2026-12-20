package com.example.DIYRestApi.repository;

import com.example.DIYRestApi.entity.Hashtag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HashtagRepository extends JpaRepository<Hashtag, Long> {
    Hashtag findByName(String name);

    List<Hashtag> findByNameContainingIgnoreCase(String query);

    List<Hashtag> findAllByOrderByNameAsc();

    List<Hashtag> findAllByOrderByIdAsc();
}
