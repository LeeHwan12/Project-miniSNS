package com.example.miniSNS.repository;

import com.example.miniSNS.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsersRepository extends JpaRepository<Users, Long> {
    Boolean existsByNickname(String nickname);
    Boolean existsByUsername(String username);
    Boolean existsByEmail(String email);
    Optional<Users> findByUsername(String username);
}
