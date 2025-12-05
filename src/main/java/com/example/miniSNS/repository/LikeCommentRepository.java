package com.example.miniSNS.repository;

import com.example.miniSNS.entity.LikeComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LikeCommentRepository extends JpaRepository<LikeComment, Long> {
    boolean existsByUser_IdAndComment_Id(Long userId, Long commentId);

    void deleteByUser_IdAndComment_Id(Long userId, Long commentId);

    int countByComment_Id(Long commentId);

    Page<LikeComment> findAllByUser_Id(Long userId, Pageable pageable);

    void deleteByComment_Id(Long id);
}
