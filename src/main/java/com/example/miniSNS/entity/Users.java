package com.example.miniSNS.entity;

import com.example.miniSNS.enums.Active;
import com.example.miniSNS.enums.Roles;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Table(
        name = "users",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_users_username", columnNames = {"username"}),
                @UniqueConstraint(name = "uk_users_email", columnNames = {"email"})
        },
        indexes = {
                @Index(name = "idx_users_username", columnList = "username"),
                @Index(name = "idx_users_email", columnList = "email")
        }
)
@EntityListeners(AuditingEntityListener.class)
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 191)
    private String username;

    @JsonIgnore
    @Column(nullable = false, length = 100)
    private String password;

    @Column(nullable = false, unique = true, length = 191)
    private String email;

    @Column(nullable = false, length = 30)
    private String phone;

    @Column(length = 100)
    private String address;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Active active = Active.ACTIVE;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Roles role = Roles.ROLE_USER;

    @Column(length = 255)
    private String intro;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(nullable = false, length = 100, unique = true)
    private String nickname;

    @Column(length = 255)
    private String profileImage;


    /* ====== 도메인 메서드/콜백 ====== */

    @PrePersist
    @PreUpdate
    private void normalize() {
        if (this.username != null) this.username = this.username.trim().toLowerCase();
        if (this.email != null) this.email = this.email.trim().toLowerCase();
        if (this.name != null) this.name = this.name.trim();
        if (this.phone != null) this.phone = this.phone.trim();
        if (this.address != null) this.address = this.address.trim();
        if (this.nickname != null) this.nickname = this.nickname.trim();
        if (this.profileImage != null) this.profileImage = this.profileImage.trim();
    }

    // 비밀번호 변경 등 필요한 세터는 도메인 메서드 형태로 노출
    public void changePassword(String encodedPassword) {
        this.password = encodedPassword;
    }

    public void updateProfile(String name, String phone, String address, String nickname) {
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.nickname = nickname;
    }


    public void updateActive(Active active) {
        if (this.active == active) {
            throw new IllegalStateException("이미 동일한 상태입니다.");
        }
        this.active = active;
    }

    public void updateProfileImage(String path) {
        if (path == null || path.isBlank()) {
            this.profileImage = null;               // 이미지 삭제 or 기본 이미지 사용
        } else {
            this.profileImage = path.trim();
        }
    }
}
