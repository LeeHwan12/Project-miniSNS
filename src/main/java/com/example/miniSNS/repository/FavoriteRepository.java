package com.example.miniSNS.repository;

import com.example.miniSNS.entity.Favorite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FavoriteRepository extends JpaRepository<Favorite,Long> {
    Boolean existsByUser_IdAndPost_Id(Long userId, Long postId);

    void deleteByUser_IdAndPost_Id(Long userId, Long postId);

    int countByPost_Id(Long postId);

    Page<Favorite> findAllByUser_Id(Long userId, Pageable pageable);

    void deleteAllByPost_Id(Long postId);
}
