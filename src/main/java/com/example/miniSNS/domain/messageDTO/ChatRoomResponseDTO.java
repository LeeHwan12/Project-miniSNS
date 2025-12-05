package com.example.miniSNS.domain.messageDTO;

import com.example.miniSNS.entity.ChatRoom;
import com.example.miniSNS.entity.Users;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
public class ChatRoomResponseDTO {

    private Long roomId;
    private Long opponentId;
    private String opponentNickname;
    private String opponentProfileImage;

    private String lastMessagePreview;
    private LocalDateTime lastMessageAt;

    private int unreadCount;

    public static ChatRoomResponseDTO of(ChatRoom room, Users opponent, int unreadCount) {
        return ChatRoomResponseDTO.builder()
                .roomId(room.getId())
                .opponentId(opponent.getId())
                .opponentNickname(opponent.getNickname())
                .opponentProfileImage(opponent.getProfileImage()) // Users 엔티티에 있다고 가정
                .lastMessagePreview(room.getLastMessagePreview())
                .lastMessageAt(room.getLastMessageAt())
                .unreadCount(unreadCount)
                .build();
    }

}
