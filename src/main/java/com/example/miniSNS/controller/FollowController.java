package com.example.miniSNS.controller;

import com.example.miniSNS.domain.followDTO.ResponseFollowDTO;
import com.example.miniSNS.entity.Users;
import com.example.miniSNS.service.FollowingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.example.miniSNS.security.CustomUserPrincipal;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/follow")
public class FollowController {

    private final FollowingService followingService;

    @GetMapping("/following")
    public ResponseEntity<List<ResponseFollowDTO>> getFollowing(Authentication auth) {
        CustomUserPrincipal principal = (CustomUserPrincipal) auth.getPrincipal();
        Long userId = principal.getId();   // 구현에 따라 getUser().getId() 일 수도 있음

        List<ResponseFollowDTO> followings = followingService.getFollowing(userId);
        return ResponseEntity.ok(followings);
    }

    @GetMapping("/follower")
    public ResponseEntity<List<ResponseFollowDTO>> getFollowers(Authentication auth) {
        CustomUserPrincipal principal = (CustomUserPrincipal) auth.getPrincipal();
        Long userId = principal.getId();

        List<ResponseFollowDTO> followers = followingService.getFollowers(userId);
        return ResponseEntity.ok(followers);
    }

    @PostMapping("/{targetId}")
    public ResponseEntity<Map<String, Boolean>> toggleFollow(@PathVariable Long targetId,
                                                             Authentication auth) {
        CustomUserPrincipal principal = (CustomUserPrincipal) auth.getPrincipal();
        Long userId = principal.getId();

        boolean nowFollowing = followingService.toggleFollow(userId, targetId);
        return ResponseEntity.ok(Map.of("nowFollowing", nowFollowing));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getMyFollowStats(
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        Long userId = principal.getId(); // 구현에 따라 getUser().getId() 일 수도 있음

        long followingCount = followingService.countFollowing(userId);
        long followerCount = followingService.countFollowers(userId);

        return ResponseEntity.ok(
                Map.of(
                        "followingCount", followingCount,
                        "followerCount", followerCount
                )
        );
    }
}
