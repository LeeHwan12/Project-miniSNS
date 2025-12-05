package com.example.miniSNS.service;

import com.example.miniSNS.entity.ChatRoom;
import com.example.miniSNS.entity.Users;
import com.example.miniSNS.repository.ChatRoomRepository;
import com.example.miniSNS.repository.UsersRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChatRoomService {

    private final ChatRoomRepository chatRoomRepository;
    private final UsersRepository usersRepository;

    @Transactional
    public ChatRoom getOrCreateRoom(Long meId, Long otherId) {

        // 🔸 자기 자신과 채팅 방지 (원하지 않으면 삭제해도 됨)
        if (meId.equals(otherId)) {
            throw new IllegalArgumentException("자기 자신과는 채팅방을 만들 수 없습니다.");
        }

        Users me = usersRepository.findById(meId)
                .orElseThrow(() -> new EntityNotFoundException("내 정보를 찾을 수 없습니다. id=" + meId));

        Users other = usersRepository.findById(otherId)
                .orElseThrow(() -> new EntityNotFoundException("상대 정보를 찾을 수 없습니다. id=" + otherId));

        return chatRoomRepository.findRoomBetween(me, other)
                .orElseGet(() -> chatRoomRepository.save(ChatRoom.create(me, other)));
    }
}
