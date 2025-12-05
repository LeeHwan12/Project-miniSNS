package com.example.miniSNS.repository;

import com.example.miniSNS.entity.Following;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FollowingRepository extends JpaRepository<Following, Long> {

    // 내가 팔로우하는 사람들 목록
    List<Following> findByFollower_Id(Long followerId);

    // 나를 팔로우하는 사람들 목록
    List<Following> findByFollowing_Id(Long followingId);

    // A가 B를 이미 팔로우 중인지 체크 (중복 팔로우 방지용)
    boolean existsByFollower_IdAndFollowing_Id(Long followerId, Long followingId);

    // 언팔로우 (A → B 관계 한 줄만 삭제)
    void deleteByFollower_IdAndFollowing_Id(Long followerId, Long followingId);

    // 선택: 팔로잉/팔로워 수 카운트
    long countByFollower_Id(Long followerId);   // 내가 팔로우하는 사람 수
    long countByFollowing_Id(Long followingId); // 나를 팔로우하는 사람 수
}
