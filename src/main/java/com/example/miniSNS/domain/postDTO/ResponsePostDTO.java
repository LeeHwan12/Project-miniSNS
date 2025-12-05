package com.example.miniSNS.domain.postDTO;

import com.example.miniSNS.entity.Post;
import com.example.miniSNS.entity.Users;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponsePostDTO {

    private Long id;
    private String title;
    private String content;
    private String image;
    private String hashtag;

    // 로그인한 유저가 좋아요 눌렀는지 여부
    private Boolean liked;
    private int likeCount;
    // 작성자 정보
    private Long userId;
    private String username;
    private String nickname;
    private String profileImage;

    private LocalDateTime created;
    private LocalDateTime updated;

    public static ResponsePostDTO of(Post post, boolean liked) {
        Users user = post.getUser();

        return ResponsePostDTO.builder()
                .id(post.getId())
                .title(post.getTitle())
                .content(post.getContent())
                .image(post.getImage())
                .hashtag(post.getHashtag())
                .liked(liked)
                .likeCount(post.getLikeCount())
                .userId(user != null ? user.getId() : null)
                .username(user != null ? user.getUsername() : null)
                .nickname(user != null ? user.getNickname() : null)
                .profileImage(user != null ? user.getProfileImage() : null)

                .created(post.getCreated())
                .updated(post.getUpdated())
                .build();
    }
}
