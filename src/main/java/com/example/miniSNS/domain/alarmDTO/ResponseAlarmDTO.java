package com.example.miniSNS.domain.alarmDTO;

import com.example.miniSNS.entity.Alarm;
import com.example.miniSNS.enums.AlarmType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ResponseAlarmDTO {

    private Long id;
    private AlarmType type;
    private String message;
    private String linkPath;
    private boolean read;
    private LocalDateTime createdAt;

    private Long senderId;
    private String senderUsername;
    private String senderNickname;
    private String senderProfileImage;

    public static ResponseAlarmDTO of(Alarm alarm) {
        return ResponseAlarmDTO.builder()
                .id(alarm.getId())
                .type(alarm.getType())
                .message(alarm.getMessage())
                .linkPath(alarm.getLinkPath())
                .read(alarm.isRead())
                .createdAt(alarm.getCreatedAt())
                .senderId(alarm.getSender() != null ? alarm.getSender().getId() : null)
                .senderUsername(alarm.getSender() != null ? alarm.getSender().getUsername() : null)
                .senderNickname(alarm.getSender() != null ? alarm.getSender().getNickname() : null)
                .senderProfileImage(alarm.getSender() != null ? alarm.getSender().getProfileImage() : null)
                .build();
    }
}
