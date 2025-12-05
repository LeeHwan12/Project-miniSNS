package com.example.miniSNS.domain.usersDTO;

import com.example.miniSNS.entity.Users;
import com.example.miniSNS.enums.Active;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Builder
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RequestUsersDTO {
    @NotBlank
    @Size(min = 4, max = 20, message = "아이디는 4~20자여야 합니다.")
    private String username;
    @NotBlank
    @Size(min = 8, max = 20, message = "비밀번호는 8~20자여야 합니다.")
    private String password;
    @NotBlank
    @Size(max = 30)
    private String name;
    @Email(message = "이메일 형식이 올바르지 않습니다.")
    private String email;
    @Pattern(regexp = "^[0-9]{10,11}$", message = "전화번호는 숫자 10~11자리여야 합니다.")
    private String phone;
    @Size(max = 100)
    private String address;
    @NotNull(message = "active는 필수입니다.")
    private Active active = Active.ACTIVE;
    @NotNull(message = "닉네임은 필수입니다.")
    @Size(max = 100,min = 2)
    private String nickname;
    @Size(max = 255)
    private String profileImage;
    @Size(max = 255)
    private String intro;
    public Users toEntity(String encodedPassword) {
        return Users.builder()
                .username(username)
                .password(encodedPassword)   // 이미 인코딩된 비번
                .name(name)
                .nickname(nickname)          // 닉네임 포함
                .email(email)
                .phone(phone)
                .profileImage(
                        (profileImage == null || profileImage.isBlank())
                                ? null
                                : profileImage
                )
                .address(address)
                .active(active)
                .intro(intro)
                .build();
    }
}
