package com.example.miniSNS.domain.usersDTO;

import com.example.miniSNS.entity.Users;
import com.example.miniSNS.enums.Active;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ResponseUserDTO {
    private Long id;
    private String name;
    private String username;
    private String email;
    private String phone;
    private String intro;
    private String address;
    private String nickname;
    private String profileImage;
    public static ResponseUserDTO fromEntity(Users user) {
        return ResponseUserDTO.builder()
                .id(user.getId())
                .name(user.getName())
                .username(user.getUsername())
                .email(user.getEmail())
                .phone(user.getPhone())
                .intro(user.getIntro())
                .address(user.getAddress())
                .nickname(user.getNickname())
                .profileImage(
                        (user.getProfileImage() == null || user.getProfileImage().isBlank())
                                ? "/images/default-profile.png"
                                : user.getProfileImage()
                )
                .build();
    }
}
