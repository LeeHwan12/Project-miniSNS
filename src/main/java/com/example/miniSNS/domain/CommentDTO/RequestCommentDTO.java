package com.example.miniSNS.domain.CommentDTO;

import com.example.miniSNS.entity.Comment;
import com.example.miniSNS.entity.Post;
import com.example.miniSNS.entity.Users;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequestCommentDTO {

    private String content;

    public Comment toEntity(Post post, Users user) {
        return Comment.builder()
                .post(post)
                .user(user)
                .content(content)
                .build();
    }
}

