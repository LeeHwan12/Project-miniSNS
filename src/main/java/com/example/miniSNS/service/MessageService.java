package com.example.miniSNS.service;

import com.example.miniSNS.domain.messageDTO.RequestMessageDTO;
import com.example.miniSNS.domain.messageDTO.ResponseMessageDTO;
import com.example.miniSNS.entity.ChatRoom;
import com.example.miniSNS.entity.Message;
import com.example.miniSNS.entity.Users;
import com.example.miniSNS.enums.AlarmType;
import com.example.miniSNS.repository.ChatRoomRepository;
import com.example.miniSNS.repository.MessageRepository;
import com.example.miniSNS.repository.UsersRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final UsersRepository usersRepository;
    private final AlarmService alarmService;
    @Transactional
    public ResponseMessageDTO createMessage(RequestMessageDTO dto, String username) {
        // 1) 방 찾기
        ChatRoom room = chatRoomRepository.findById(dto.getRoomId())
                .orElseThrow(() -> new EntityNotFoundException("room not found"));

        // 2) 보낸 사람 찾기 (username 기준)
        Users sender = usersRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("sender not found"));

        // 3) 방 참여자 검증
        if (!room.hasUser(sender.getId())) {
            throw new AccessDeniedException("이 채팅방에 메시지를 보낼 수 없습니다.");
        }

        // 4) 엔티티 생성
        Message message = dto.toEntity(sender);
        message.setRoom(room);
        message.setIsRead(false);

        // 5) 저장
        Message saved = messageRepository.save(message);

        // 6) 🔔 알림 생성 (상대방에게)
        Users receiver = resolveReceiver(room, sender);   // 아래 유틸 메서드 참고

        // 혹시나 방 참여자가 1명 뿐이거나 구조가 다르면 null 방지
        if (receiver != null && !receiver.getId().equals(sender.getId())) {
            alarmService.createAlarm(
                    receiver,                // 알림 받는 사람
                    sender,                  // 보낸 사람
                    AlarmType.MESSAGE,       // DM 타입
                    buildMessageAlarmText(sender),  // 알림 문구
                    "/chat/rooms/" + room.getId(),  // 클릭 시 이동 경로(프론트 라우팅에 맞게 수정)
                    null,                    // targetPostId
                    null,                    // targetCommentId
                    saved.getId()            // targetMessageId
            );
        }

        // 6) DTO 변환
        return ResponseMessageDTO.of(saved);
    }

    @Transactional(readOnly = true)
    public Page<ResponseMessageDTO> getMessagesPage(Long roomId, Long meId, Pageable pageable) {
        ChatRoom room = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new EntityNotFoundException("room not found"));

        if (!room.hasUser(meId)) {
            throw new AccessDeniedException("이 채팅방에 접근할 수 없습니다.");
        }

        return messageRepository.findByRoomOrderByCreatedAtDesc(room, pageable)
                .map(ResponseMessageDTO::of);
    }

    /**
     * 채팅방에서 sender를 기준으로 상대방(수신자) 찾기
     * - ChatRoom이 user1/user2 구조라고 가정한 예시
     */
    private Users resolveReceiver(ChatRoom room, Users sender) {
        Users u1 = room.getUser1();
        Users u2 = room.getUser2();
        if (u1 != null && u1.getId().equals(sender.getId())) {
            return u2;
        } else if (u2 != null && u2.getId().equals(sender.getId())) {
            return u1;
        } else {
            // 혹시라도 구조가 다르거나, 나중에 다대다 방이면 여기만 수정
            return null;
        }
    }
    /**
     * DM 알림 문구
     */
    private String buildMessageAlarmText(Users sender) {
        String name = sender.getNickname() != null
                ? sender.getNickname()
                : sender.getUsername();

        return name + " 님이 새 메시지를 보냈습니다.";
    }

}
