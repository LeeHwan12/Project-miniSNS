package com.example.miniSNS.repository;

import com.example.miniSNS.entity.Alarm;
import com.example.miniSNS.enums.AlarmType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlarmRepository extends JpaRepository<Alarm,Long> {
    // 내가 받은 알림 최신순
    List<Alarm> findTop50ByReceiver_IdOrderByIdDesc(Long receiverId);
    // 안 읽은 알림 개수
    long countByReceiver_IdAndReadIsFalse(Long receiverId);

    Long countByReceiver_IdAndTypeAndReadIsFalse(Long receiverId, AlarmType alarmType);

    Long countByReceiver_IdAndReadIsFalseAndTypeNot(Long receiverId, AlarmType alarmType);
}
