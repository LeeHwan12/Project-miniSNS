package com.example.miniSNS.domain.CommentDTO;

import com.example.miniSNS.entity.Comment;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseCommentDTO {

    private Long id;
    private String content;

    // 작성자 정보
    private String username;
    private String nickname;
    private String profileImage;

    // 좋아요/싫어요 상태 (현재 로그인 유저 기준)
    private Boolean liked;
    private Boolean hated;

    // 댓글이 받은 총 좋아요/싫어요 개수
    private int likeCount;
    private int hateCount;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * 좋아요/싫어요 여부는 Comment 엔티티에서 계산 불가 → Service에서 계산한 값을 넣어야 함.
     */
    public static ResponseCommentDTO of(Comment comment,
                                        boolean liked,
                                        boolean hated,
                                        int likeCount,
                                        int hateCount) {

        return ResponseCommentDTO.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .username(comment.getUser() != null ? comment.getUser().getUsername() : null)
                .nickname(comment.getUser() != null ? comment.getUser().getNickname() : null)
                .profileImage(comment.getUser() != null ? comment.getUser().getProfileImage() : null)
                .liked(liked)
                .hated(hated)
                .likeCount(likeCount)
                .hateCount(hateCount)
                .createdAt(comment.getCreated())
                .updatedAt(comment.getUpdated())
                .build();
    }
}
