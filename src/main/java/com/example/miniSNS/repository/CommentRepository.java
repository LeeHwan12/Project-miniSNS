package com.example.miniSNS.repository;

import com.example.miniSNS.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    // 게시글 기준 댓글 조회
    List<Comment> findByPost_IdOrderByCreatedAsc(Long postId);

    // 댓글 수정/삭제 권한 체크 (작성자 일치 여부)
    Optional<Comment> findByIdAndUser_Id(Long commentId, Long userId);

    // 게시글 삭제 시 댓글 전체 삭제
    void deleteByPost_Id(Long postId);

    int countByPost_Id(Long postId);
}
