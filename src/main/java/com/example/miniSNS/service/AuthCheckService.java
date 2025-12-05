package com.example.miniSNS.service;

import com.example.miniSNS.repository.UsersRepository;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AuthCheckService {
    private final UsersRepository usersRepository;

    private static final Pattern USERNAME_RULE = Pattern.compile("^[a-z0-9_]{4,20}$");
    private static final Pattern EMAIL_RULE = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private String norm(String s) { return s == null ? "" : s.trim().toLowerCase(); }

    public void validateUsernameFormat(String username) {
        if (!StringUtils.hasText(username)) throw new IllegalArgumentException("아이디를 입력하세요.");
        String v = norm(username);
        if (!USERNAME_RULE.matcher(v).matches())
            throw new IllegalArgumentException("아이디 형식이 올바르지 않습니다.");
    }

    public void validateEmailFormat(String email) {
        if (!StringUtils.hasText(email)) throw new IllegalArgumentException("이메일을 입력하세요.");
        String v = norm(email);
        if (!EMAIL_RULE.matcher(v).matches())
            throw new IllegalArgumentException("이메일 형식이 올바르지 않습니다.");
    }

    public boolean isUsernameAvailable(String username) {
        String v = norm(username);
        Boolean exists = usersRepository.existsByUsername(v);
        return exists == null ? true : !exists;
    }

    public boolean isEmailAvailable(String email) {
        String v = norm(email);
        Boolean exists = usersRepository.existsByEmail(v);
        return exists == null ? true : !exists;
    }
}
