package com.example.miniSNS.domain.followDTO;

import com.example.miniSNS.entity.Following;
import com.example.miniSNS.entity.Users;
import lombok.*;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponseFollowDTO {
    private Long id; // Following 관계 ID
    private Long userId; // 상대 사용자 ID
    private String nickname;
    private String profileImage;

    public static ResponseFollowDTO fromFollowingList(Following follow) {
        Users user = follow.getFollowing(); // 내가 팔로우하는 사람
        return ResponseFollowDTO.builder()
                .id(follow.getId())
                .userId(user.getId())
                .nickname(user.getNickname())
                .profileImage(user.getProfileImage())
                .build();
    }

    public static ResponseFollowDTO fromFollowerList(Following follow) {
        Users user = follow.getFollower(); // 나를 팔로우하는 사람
        return ResponseFollowDTO.builder()
                .id(follow.getId())
                .userId(user.getId())
                .nickname(user.getNickname())
                .profileImage(user.getProfileImage())
                .build();
    }
}
