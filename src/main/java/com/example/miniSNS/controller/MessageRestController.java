package com.example.miniSNS.controller;

import com.example.miniSNS.domain.messageDTO.ResponseMessageDTO;
import com.example.miniSNS.security.CustomUserPrincipal;
import com.example.miniSNS.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page; // ← 이거!!!
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class MessageRestController {

    private final MessageService messageService;

    @GetMapping("/room/{roomId}/messages")
    public Page<ResponseMessageDTO> getRoomMessages(
            @PathVariable Long roomId,
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        if (principal == null) {
            throw new IllegalStateException("로그인 필요");
        }
        Long meId = principal.getId();
        Pageable pageable = PageRequest.of(page, size);

        return messageService.getMessagesPage(roomId, meId, pageable);
    }
}
