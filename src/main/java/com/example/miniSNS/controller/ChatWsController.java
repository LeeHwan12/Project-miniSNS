// ChatWsController.java
package com.example.miniSNS.controller;

import com.example.miniSNS.domain.messageDTO.RequestMessageDTO;
import com.example.miniSNS.domain.messageDTO.ResponseMessageDTO;
import com.example.miniSNS.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class ChatWsController {

    private final MessageService messageService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send")   // 클라이언트: /app/chat.send 로 SEND
    public void handleSend(@Payload RequestMessageDTO dto,
                           Principal principal) {

        if (principal == null) {
            throw new IllegalStateException("로그인된 사용자만 채팅을 보낼 수 있습니다.");
        }

        String username = principal.getName();

        // 🔹 DB 저장 + DTO 변환
        ResponseMessageDTO saved = messageService.createMessage(dto, username);

        // 🔹 같은 방 구독자에게 브로드캐스트
        String destination = "/topic/chatroom/" + dto.getRoomId();
        messagingTemplate.convertAndSend(destination, saved);
    }
}
