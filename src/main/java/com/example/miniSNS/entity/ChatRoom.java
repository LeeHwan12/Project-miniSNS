package com.example.miniSNS.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class ChatRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // DM이니까 2명 고정
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user1_id", nullable = false)
    private Users user1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user2_id", nullable = false)
    private Users user2;

    // 최근 메시지 내용 (채팅 목록에 간단히 보여줄 용도)
    @Column(length = 255)
    private String lastMessagePreview;

    // 마지막 메시지 시간
    private LocalDateTime lastMessageAt;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    /** 이 방에 해당 유저가 포함되는지 체크 */
    public boolean hasUser(Long userId) {
        return user1.getId().equals(userId) || user2.getId().equals(userId);
    }

    /** 나 기준으로 상대방 반환 (DM 리스트에서 상대 정보 보여줄 때) */
    public Users getOpponent(Long myId) {
        if (user1.getId().equals(myId)) return user2;
        if (user2.getId().equals(myId)) return user1;
        return null;
    }

    /** 마지막 메시지 정보 업데이트 (메시지 저장 시 함께 호출) */
    public void updateLastMessage(String content, LocalDateTime time) {
        this.lastMessagePreview = content;
        this.lastMessageAt = time;
    }

    /** user1/user2 순서를 강제해서 방 중복 방지용 팩토리 */
    public static ChatRoom create(Users a, Users b) {
        // id 기준으로 항상 작은 쪽을 user1으로 두면,
        // (A,B) (B,A) 중복 방 생성 방지에 도움 됨
        if (a.getId() < b.getId()) {
            return ChatRoom.builder()
                    .user1(a)
                    .user2(b)
                    .build();
        } else {
            return ChatRoom.builder()
                    .user1(b)
                    .user2(a)
                    .build();
        }
    }
}
