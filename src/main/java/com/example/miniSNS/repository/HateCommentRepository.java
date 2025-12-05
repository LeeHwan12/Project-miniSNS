package com.example.miniSNS.repository;

import com.example.miniSNS.entity.HateComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;

public interface HateCommentRepository extends CrudRepository<HateComment, Long> {
    boolean existsByUser_IdAndComment_Id(Long userId, Long commentId);

    // 싫어요 취소
    void deleteByUser_IdAndComment_Id(Long userId, Long commentId);

    // 댓글 하나에 대한 싫어요 개수
    int countByComment_Id(Long commentId);

    // 특정 유저가 싫어요한 댓글 목록 (필요하면 사용)
    Page<HateComment> findAllByUser_Id(Long userId, Pageable pageable);

    void deleteByComment_Id(Long id);
}
