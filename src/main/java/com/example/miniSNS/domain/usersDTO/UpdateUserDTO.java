package com.example.miniSNS.domain.usersDTO;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateUserDTO {

    @NotNull(message = "닉네임은 필수입니다.")
    @Size(max = 100, min = 2)
    private String nickname;

    @Email(message = "이메일 형식이 올바르지 않습니다.")
    private String email;

    @Pattern(regexp = "^[0-9]{10,11}$", message = "전화번호는 숫자 10~11자리여야 합니다.")
    private String phone;

    @Size(max = 100)
    private String address;

    @Size(max = 255)
    private String intro;      // Users 엔티티에 intro 있다면 포함
}
