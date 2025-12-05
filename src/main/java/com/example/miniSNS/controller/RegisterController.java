package com.example.miniSNS.controller;

import com.example.miniSNS.domain.usersDTO.*;
import com.example.miniSNS.enums.Active;
import com.example.miniSNS.service.UsersService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;

@RestController
@RequestMapping("/api/users") // ✅ 리소스 경로로 통일
@RequiredArgsConstructor
public class RegisterController {

    private final UsersService usersService;

    /** 회원가입 */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResponseUserDTO> addUser(
            @RequestPart("user") @Valid RequestUsersDTO dto,
            @RequestPart(value = "profileImage", required = false) MultipartFile file
    ) {
        ResponseUserDTO created = usersService.addUser(dto, file);
        return ResponseEntity
                .created(URI.create("/api/users/" + created.getId()))
                .body(created);
    }

    /** 프로필 수정 (부분 수정) */
    @PatchMapping(
            value = "/{id}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<ResponseUserDTO> updateUser(
            @PathVariable Long id,
            @RequestPart("user") @Valid UpdateUserDTO dto,
            @RequestPart(value = "profileImage", required = false) MultipartFile file
    ) {
        ResponseUserDTO updated = usersService.updateUser(id, dto, file);
        return ResponseEntity.ok(updated);
    }

    /** 비밀번호 변경 */
    @PatchMapping("/{id}/password")
    public ResponseEntity<Void> changePassword(
            @PathVariable Long id,
            @Valid @RequestBody ChangePasswordDTO dto
    ) {
        usersService.changePassword(id, dto.getOldPassword(), dto.getNewPassword());
        return ResponseEntity.noContent().build(); // ✅ 204
    }

    /** 활성/비활성 전환 */
    @PatchMapping("/{id}/active")
    public ResponseEntity<ResponseUserDTO> changeActive(
            @PathVariable Long id,
            @Valid @RequestBody ChangeActiveDTO dto
    ) {
        ResponseUserDTO result = (dto.getActive() == Active.ACTIVE)
                ? usersService.activateUser(id)
                : usersService.deactivateUser(id);
        return ResponseEntity.ok(result);
    }
}
