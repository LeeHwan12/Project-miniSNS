package com.example.miniSNS.service;

import com.example.miniSNS.domain.followDTO.RequestFollowDTO;
import com.example.miniSNS.domain.followDTO.ResponseFollowDTO;
import com.example.miniSNS.entity.Following;
import com.example.miniSNS.entity.Users;
import com.example.miniSNS.enums.AlarmType;
import com.example.miniSNS.repository.FollowingRepository;
import com.example.miniSNS.repository.UsersRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FollowingService {

    private final FollowingRepository followingRepository;
    private final UsersRepository usersRepository;
    private final AlarmService alarmService;   // 🔔 알림 서비스 주입
    @Transactional(readOnly = true)
    public List<ResponseFollowDTO> getFollowing(Long userId) {
        return followingRepository
                .findByFollower_Id(userId)          // ✅ follower 기준
                .stream()
                .map(ResponseFollowDTO::fromFollowingList) // ✅ following 쪽으로 매핑
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ResponseFollowDTO> getFollowers(Long userId) {
        return followingRepository
                .findByFollowing_Id(userId)
                .stream()
                .map(ResponseFollowDTO::fromFollowerList)
                .toList();

    }

    @Transactional
    public boolean toggleFollow(Long userId, Long targetUserId) {

        Users follower = usersRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found (follower)"));

        Users following = usersRepository.findById(targetUserId)
                .orElseThrow(() -> new EntityNotFoundException("User not found (following)"));

        if (userId.equals(targetUserId)) {
            throw new IllegalArgumentException("자기 자신은 팔로우할 수 없습니다.");
        }

        boolean exists = followingRepository
                .existsByFollower_IdAndFollowing_Id(userId, targetUserId);

        if (exists) {
            followingRepository.deleteByFollower_IdAndFollowing_Id(userId, targetUserId);
            return false; // 이제 언팔로우 상태
        } else {
            Following follow = Following.builder()
                    .follower(follower)
                    .following(following)
                    .build();
            followingRepository.save(follow);

            alarmService.createAlarm(
                    following,          // receiver: 팔로우 당한 사람
                    follower,           // sender: 팔로우한 사람
                    AlarmType.FOLLOWED, // FOLLOWED 타입
                    buildFollowMessage(follower),   // 알림 텍스트
                    "/profile/" + follower.getId(), // 클릭 시 이동 경로 (팔로우한 사람 프로필)
                    null,
                    null,
                    null
            );
            return true; // 이제 팔로우 상태
        }
    }

    private String buildFollowMessage(Users follower) {
        // 닉네임 없으면 username으로 fallback
        String name = follower.getNickname() != null
                ? follower.getNickname()
                : follower.getUsername();
        return name + " 님이 회원님을 팔로우하기 시작했습니다.";
    }

    @Transactional(readOnly = true)
    public long countFollowing(Long userId) {
        return followingRepository.countByFollower_Id(userId);
    }

    @Transactional(readOnly = true)
    public long countFollowers(Long userId) {
        return followingRepository.countByFollowing_Id(userId);
    }
}
