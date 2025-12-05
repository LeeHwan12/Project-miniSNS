package com.example.miniSNS.service;

import com.example.miniSNS.domain.usersDTO.RequestUsersDTO;
import com.example.miniSNS.domain.usersDTO.ResponseUserDTO;
import com.example.miniSNS.domain.usersDTO.UpdateUserDTO;
import com.example.miniSNS.entity.Users;
import com.example.miniSNS.enums.Active;
import com.example.miniSNS.repository.UsersRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UsersService {

    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;

    @Transactional
    public ResponseUserDTO addUser(RequestUsersDTO dto, MultipartFile file) {
        // 중복 검증
        if (usersRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("이미 사용 중인 사용자명입니다.");
        }
        if (usersRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
        }
        if (usersRepository.existsByNickname(dto.getNickname())) {
            throw new IllegalArgumentException("이미 사용 중인 닉네임입니다.");
        }
        // 1) 비밀번호 인코딩
        String encodedPw = passwordEncoder.encode(dto.getPassword());

        String savedPath = null;

        if (file != null && !file.isEmpty()) {
            savedPath = fileStorageService.save(file); // static/S3 업로드
        }

        // 2) DTO → 엔티티 변환 (이미 인코딩된 비밀번호 전달)
        Users user = dto.toEntity(encodedPw);

        if (savedPath != null) {
            user.updateProfileImage(savedPath);
        }
        // 3) 저장 후 DTO로 변환
        Users saved = usersRepository.save(user);
        return ResponseUserDTO.fromEntity(saved);
    }

    @Transactional
    public ResponseUserDTO updateUser(Long id, UpdateUserDTO dto, MultipartFile file) {
        Users user = usersRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("유저를 찾을 수 없습니다."));

        // 닉네임 (필수라면 그냥 세팅)
        if (dto.getNickname() != null) {
            user.setNickname(dto.getNickname());
        }

        // 이메일
        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
        }

        // 전화번호 → ❗ 여기 중요
        if (dto.getPhone() != null) {
            user.setPhone(dto.getPhone());
        }
        // dto.getPhone()가 null이면 기존 user.getPhone() 유지됨

        // 주소
        if (dto.getAddress() != null) {
            user.setAddress(dto.getAddress());
        }

        // intro
        if (dto.getIntro() != null) {
            user.setIntro(dto.getIntro());
        }

        // 프로필 이미지 처리 (새 파일 있으면 저장 후 경로 반영)
        if (file != null && !file.isEmpty()) {
            String storedPath = fileStorageService.save(file);
            user.setProfileImage(storedPath);
        }

        Users saved = usersRepository.save(user);
        return ResponseUserDTO.fromEntity(saved);
    }

    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("사용자를 찾을 수 없습니다."));
        // 기존 비밀번호 확인
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException("기존 비밀번호가 올바르지 않습니다.");
        }
        // 새 비밀번호가 기존과 동일한지 확인
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new IllegalArgumentException("이전 비밀번호와 동일합니다.");
        }
        // 새 비밀번호 암호화 후 저장
        user.changePassword(passwordEncoder.encode(newPassword));
    }



    @Transactional
    public ResponseUserDTO deactivateUser(Long userId) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("사용자를 찾을 수 없습니다"));
        if (user.getActive() == Active.INACTIVE) {
            return ResponseUserDTO.fromEntity(user);
        }
        user.updateActive(Active.INACTIVE);   // ✅ 핵심: 상태를 바꿔야 함
        return ResponseUserDTO.fromEntity(user);
    }

    @Transactional
    public ResponseUserDTO activateUser(Long userId) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(()-> new EntityNotFoundException("사용자를 찾을 수 없습니다."));
        if (user.getActive() == Active.ACTIVE) {
            return ResponseUserDTO.fromEntity(user);
        }
        user.updateActive(Active.ACTIVE);
        return ResponseUserDTO.fromEntity(user);
    }

    public Users findUserById(Long userId) {
        return usersRepository.findById(userId).orElseThrow(()-> new EntityNotFoundException("회원정보를 찾을 수 없습니다."));
    }

    public Users findUserByUsername(String username) {
        return usersRepository.findByUsername(username).orElseThrow(()->new EntityNotFoundException("회원정보를 찾을 수 없습니다."));
    }

    public ResponseUserDTO findResponseUserDTOByUsername(String username) {
        Users user = findUserByUsername(username);
        return ResponseUserDTO.fromEntity(user);
    }

    public ResponseUserDTO findResponseUserDTOById(Long userId) {
        Users user = findUserById(userId);
        return ResponseUserDTO.fromEntity(user);
    }
}
