package com.example.DIYRestApi.repository;

import com.example.DIYRestApi.entity.Album;
import com.example.DIYRestApi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AlbumRepository extends JpaRepository<Album, Long> {

    List<Album> findAlbumByUserIdOrderByIdAsc(Long userId);

}
