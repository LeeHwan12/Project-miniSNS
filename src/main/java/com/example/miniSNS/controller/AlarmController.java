package com.example.miniSNS.controller;

import com.example.miniSNS.domain.alarmDTO.ResponseAlarmDTO;
import com.example.miniSNS.enums.AlarmType;
import com.example.miniSNS.service.AlarmService;
import com.example.miniSNS.service.UsersService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/alarm")
public class AlarmController {

    private final AlarmService alarmService;
    private final UsersService usersService;
    @GetMapping
    public ResponseEntity<List<ResponseAlarmDTO>> getMyAlarms(Principal principal) {
        String username = principal.getName();
        Long receiverId = usersService.findUserByUsername(username).getId();
        List<ResponseAlarmDTO> alarms = alarmService.getAlarms(receiverId);
        return ResponseEntity.ok(alarms);
    }
    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(Principal principal) {
        String username = principal.getName();
        Long receiverId = usersService.findUserByUsername(username).getId();
        long count = alarmService.getUnreadCount(receiverId);
        return ResponseEntity.ok(Map.of("count",count));
    }

    @PatchMapping("/{alarmId}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long alarmId, Principal principal) {
        String username = principal.getName();
        Long receiverId = usersService.findUserByUsername(username).getId();
        alarmService.markAsRead(alarmId, receiverId);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/all-read")
    public ResponseEntity<Void> markAllRead(Principal principal) {
        String username = principal.getName();
        Long receiverId = usersService.findUserByUsername(username).getId();
        alarmService.markAllAsRead(receiverId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{alarmId}")
    public ResponseEntity<Void> deleteAlarm(@PathVariable Long alarmId, Principal principal) {
        String username = principal.getName();
        Long receiverId = usersService.findUserByUsername(username).getId();
        alarmService.deleteAlarm(alarmId, receiverId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/general")
    public ResponseEntity<List<ResponseAlarmDTO>> getGeneralAlarms(Principal principal) {
        String username = principal.getName();
        Long receiverId = usersService.findUserByUsername(username).getId();

        List<ResponseAlarmDTO> alarms = alarmService.getAlarms(receiverId)
                .stream()
                .filter(a -> a.getType() != AlarmType.MESSAGE) // DM 제외
                .toList();

        return ResponseEntity.ok(alarms);
    }

    @GetMapping("/dm")
    public ResponseEntity<List<ResponseAlarmDTO>> getDmAlarms(Principal principal) {
        String username = principal.getName();
        Long receiverId = usersService.findUserByUsername(username).getId();

        List<ResponseAlarmDTO> alarms = alarmService.getAlarms(receiverId)
                .stream()
                .filter(a -> a.getType() == AlarmType.MESSAGE)
                .toList();

        return ResponseEntity.ok(alarms);
    }

    @GetMapping("/general/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadGeneralCount(Principal principal) {
        String username = principal.getName();
        Long receiverId = usersService.findUserByUsername(username).getId();

        long count = alarmService.getUnreadCount(receiverId, false);
        return ResponseEntity.ok(Map.of("count", count));
    }

    @GetMapping("/dm/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadDmCount(Principal principal) {
        String username = principal.getName();
        Long receiverId = usersService.findUserByUsername(username).getId();

        long count = alarmService.getUnreadCount(receiverId, true);
        return ResponseEntity.ok(Map.of("count", count));
    }
}
