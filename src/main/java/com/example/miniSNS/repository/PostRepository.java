package com.example.miniSNS.repository;

import com.example.miniSNS.entity.Post;
import com.example.miniSNS.entity.Users;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long> {

    // 해시태그 완전 일치
    Page<Post> findAllByHashtag(String hashtag, Pageable pageable);

    // 제목 완전 일치
    Page<Post> findAllByTitle(String title, Pageable pageable);

    // 제목 부분 검색
    Page<Post> findAllByTitleContaining(String keyword, Pageable pageable);

    // 작성자 기준 조회 ①: user.id로 검색
    Page<Post> findAllByUser_Id(Long userId, Pageable pageable);

    // 작성자 기준 조회 ②: Users 엔티티로 검색
    Page<Post> findAllByUser(Users user, Pageable pageable);

    Page<Post> findAllByUser_Username(String username, Pageable pageable);

    @EntityGraph(attributePaths = "user")
    Optional<Post> findWithUserById(Long id);
}
