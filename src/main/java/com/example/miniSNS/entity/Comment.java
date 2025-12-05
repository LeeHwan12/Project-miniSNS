package com.example.miniSNS.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "comment")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private Users user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id")
    private Post post;

    @Column(nullable = false, length = 255)
    private String content;

    @Column private LocalDateTime created;
    @Column private LocalDateTime updated;

    // 유저별 좋아요는 LikeComment 테이블이 관리하고
    // Comment는 숫자만 들고 있음
    @Column(nullable = false)
    private int likeCount = 0;

    // 싫어요도 동일 (별도 테이블)
    @Column(nullable = false)
    private int hateCount = 0;

    @PrePersist
    public void prePersist() {
        this.created = LocalDateTime.now();
        this.updated = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updated = LocalDateTime.now();
    }

    public void updateComment(String content) {
        this.content = content;
    }
}
