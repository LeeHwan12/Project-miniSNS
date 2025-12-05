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
@Table(name = "post")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 255)
    private String content;

    @Column(length = 255)
    private String image;

    @Column(length = 255)
    private String hashtag;



    @Column
    private LocalDateTime created;

    @Column
    private LocalDateTime updated;

    // 좋아요 개수만 저장 (Boolean favorite 삭제)
    @Column(nullable = false)
    private int likeCount = 0;


    /** ===== 자동 날짜 설정 ===== */

    @PrePersist
    public void prePersist() {
        this.created = LocalDateTime.now();
        this.updated = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updated = LocalDateTime.now();
    }


    /** ===== 게시글 수정 ===== */
    public void update(String title,
                       String content,
                       String image,
                       String hashtag) {
        this.title = title;
        this.content = content;
        this.image = image;
        this.hashtag = hashtag;
    }

}
