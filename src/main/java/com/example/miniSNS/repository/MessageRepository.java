package com.example.miniSNS.repository;

import com.example.miniSNS.entity.ChatRoom;
import com.example.miniSNS.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
    Page<Message> findByRoomOrderByCreatedAtDesc(ChatRoom room, Pageable pageable);
    int countByRoomAndIsReadIsFalseAndSender_IdNot(ChatRoom room, Long myId);

}
