package com.example.miniSNS.service;

import com.example.miniSNS.domain.alarmDTO.ResponseAlarmDTO;
import com.example.miniSNS.entity.Alarm;
import com.example.miniSNS.entity.Users;
import com.example.miniSNS.enums.AlarmType;
import com.example.miniSNS.repository.AlarmRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlarmService {

    private final AlarmRepository alarmRepository;

    @Transactional
    public void createAlarm(Users receiver, Users sender,
                                        AlarmType type, String message, String linkPath,
                                        Long targetPostId,
                                        Long targetCommentId,
                                        Long targetMessageId
                                        ) {
        Alarm alarm = Alarm.builder()
                .receiver(receiver)
                .sender(sender)
                .type(type)
                .message(message)
                .linkPath(linkPath)
                .targetPostId(targetPostId)
                .targetCommentId(targetCommentId)
                .targetMessageId(targetMessageId)
                .build();
        alarmRepository.save(alarm);
    }

    @Transactional(readOnly = true)
    public List<ResponseAlarmDTO> getAlarms(Long receiverId) {
        List<Alarm> list = alarmRepository.findTop50ByReceiver_IdOrderByIdDesc(receiverId);
        return list.stream().map(ResponseAlarmDTO::of).toList();
    }

    @Transactional(readOnly = true)
    public Long getUnreadCount(Long receiverId) {
        return  alarmRepository.countByReceiver_IdAndReadIsFalse(receiverId);
    }
    @Transactional(readOnly = true)
    public Long getUnreadCount(Long receiverId, boolean dmOnly) {
        if (dmOnly) {
            return alarmRepository.countByReceiver_IdAndTypeAndReadIsFalse(receiverId, AlarmType.MESSAGE);
        }
        return alarmRepository.countByReceiver_IdAndReadIsFalseAndTypeNot(receiverId, AlarmType.MESSAGE);
    }

    @Transactional
    public void markAsRead(Long alarmId,Long receiverId) {
        Alarm alarm = alarmRepository.findById(alarmId)
                .orElseThrow(()->new EntityNotFoundException("Alarm not found"));
        if(!alarm.getReceiver().getId().equals(receiverId)) {
            throw new IllegalArgumentException("Receiver id not match");
        }
        alarm.markRead();
    }

    @Transactional
    public void markAllAsRead(Long receiverId) {
        List<Alarm> list = alarmRepository.findTop50ByReceiver_IdOrderByIdDesc(receiverId);
        list.stream().filter(a->!a.isRead())
                .forEach(Alarm::markRead);
    }
    @Transactional
    public void deleteAlarm(Long alarmId,Long receiverId) {
        Alarm alarm = alarmRepository.findById(alarmId)
                .orElseThrow(() -> new EntityNotFoundException("Alarm not found"));

        if (!alarm.getReceiver().getId().equals(receiverId)) {
            throw new IllegalArgumentException("삭제 권한이 없습니다.");
        }
        alarmRepository.deleteById(alarmId);
    }

}
