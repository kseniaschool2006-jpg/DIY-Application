package com.example.DIYRestApi.repository;

import com.example.DIYRestApi.entity.Hashtag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HashtagRepository extends JpaRepository<Hashtag, Long> {
    Hashtag findByName(String name); //для поиска существующего хештега
}
