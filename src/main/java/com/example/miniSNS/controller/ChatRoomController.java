package com.example.miniSNS.controller;

import com.example.miniSNS.entity.ChatRoom;
import com.example.miniSNS.security.CustomUserPrincipal;
import com.example.miniSNS.service.ChatRoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatRoomController {

    private final ChatRoomService chatRoomService;

    // DM 버튼 눌렀을 때 호출
    @PostMapping("/room")
    public Map<String, Long> getOrCreateRoom(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestParam Long otherUserId
    ) {
        Long meId = principal.getId();
        ChatRoom room = chatRoomService.getOrCreateRoom(meId, otherUserId);
        return Map.of("roomId", room.getId());
    }
}
