package com.example.miniSNS.domain.postDTO;

import com.example.miniSNS.entity.Post;
import com.example.miniSNS.entity.Users;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequestPostDTO {

    @NotBlank(message = "제목은 필수 입력 항목입니다.")
    @Size(max = 100, message = "제목은 100자 이하로 입력해주세요.")
    private String title;

    @NotBlank(message = "내용은 필수 입력 항목입니다.")
    @Size(max = 255, message = "내용은 255자 이하로 입력해주세요.")
    private String content;

    @Size(max = 255, message = "이미지 경로는 255자 이하로 입력해주세요.")
    private String image;

    @Size(max = 255, message = "해시태그는 255자 이하로 입력해주세요.")
    @Pattern(regexp = "^[a-zA-Z0-9가-힣#\\s]*$", message = "해시태그에는 특수문자를 포함할 수 없습니다.")
    private String hashtag;

    // favorite 필드 삭제

    public Post toEntity(Users user) {
        return Post.builder()
                .user(user)
                .title(this.title)
                .content(this.content)
                .image(this.image)
                .hashtag(this.hashtag)
                .build();
    }
}
