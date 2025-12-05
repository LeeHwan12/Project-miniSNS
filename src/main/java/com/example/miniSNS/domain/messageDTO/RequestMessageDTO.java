package com.example.miniSNS.domain.messageDTO;

import com.example.miniSNS.entity.Message;
import com.example.miniSNS.entity.Users;
import com.example.miniSNS.enums.MessageType;
import lombok.*;

@Getter
@Setter   // 🔹 WebSocket JSON 바인딩에 필요
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class RequestMessageDTO {

    @NonNull
    private Long roomId;        // 🔹 꼭 필요

    @NonNull
    private String content;

    private MessageType type = MessageType.TEXT;

    // isRead는 생성 시 항상 false로 강제할 거면 DTO에서 빼도 됨
    // private Boolean isRead = false;

    public Message toEntity(Users sender) {
        return Message.builder()
                .room(null)           // 서비스에서 setRoom 해줄 예정
                .sender(sender)
                .content(content)
                .imageUrl(null)       // 추후 파일 지원 시 확장
                .type(type)
                .isRead(false)
                .build();
    }
}
