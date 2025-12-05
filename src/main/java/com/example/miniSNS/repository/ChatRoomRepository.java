package com.example.miniSNS.repository;

import com.example.miniSNS.entity.ChatRoom;
import com.example.miniSNS.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ChatRoomRepository extends JpaRepository<ChatRoom,Long> {
    @Query("""
           select r
           from ChatRoom r
           where (r.user1 = :u1 and r.user2 = :u2)
              or (r.user1 = :u2 and r.user2 = :u1)
           """)
    Optional<ChatRoom> findRoomBetween(Users u1, Users u2);

    List<ChatRoom> findByUser1OrUser2(Users user1, Users user2);
}
