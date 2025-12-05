package com.example.miniSNS.domain.messageDTO;

import com.example.miniSNS.entity.Message;
import com.example.miniSNS.enums.MessageType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class ResponseMessageDTO {

    private Long id;
    private Long senderId;
    private String senderNickname;

    private String content;
    private String imageUrl;

    private MessageType type;
    private Boolean isRead;
    private LocalDateTime createdAt;

    public static ResponseMessageDTO of(Message message) {
        return ResponseMessageDTO.builder()
                .id(message.getId())
                .senderId(message.getSender().getId())
                .senderNickname(message.getSender().getNickname())
                .content(message.getContent())
                .imageUrl(message.getImageUrl())
                .type(message.getType())
                .isRead(message.getIsRead())
                .createdAt(message.getCreatedAt())
                .build();
    }
}
