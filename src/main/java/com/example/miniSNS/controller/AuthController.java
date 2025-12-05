package com.example.miniSNS.controller;

import com.example.miniSNS.security.CustomUserPrincipal;
import com.example.miniSNS.service.AuthCheckService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final org.springframework.security.web.context.SecurityContextRepository securityContextRepository =
            new org.springframework.security.web.context.HttpSessionSecurityContextRepository();
    private final AuthCheckService authCheckService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body,
                                   HttpServletRequest req, HttpServletResponse res) {
        String username = body.get("username");
        String password = body.get("password");

        try {
            var auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );

            // 세션 보장
            req.getSession(true);

            // 컨텍스트 저장
            var context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, req, res);

            return ResponseEntity.ok(Map.of("message", "logged-in"));
        }
        // ====== 에러 세분화 ======
        catch (LockedException e) {
            return error(HttpStatus.LOCKED, "ACCOUNT_LOCKED", "계정이 잠겨 있습니다.", "username");
        } catch (DisabledException e) {
            return error(HttpStatus.FORBIDDEN, "ACCOUNT_DISABLED", "비활성화된 계정입니다.", "username");
        } catch (AccountExpiredException e) {
            return error(HttpStatus.FORBIDDEN, "ACCOUNT_EXPIRED", "만료된 계정입니다.", "username");
        } catch (CredentialsExpiredException e) {
            return error(HttpStatus.UNAUTHORIZED, "CREDENTIALS_EXPIRED", "비밀번호가 만료되었습니다.", "password");
        } catch (BadCredentialsException e) {
            // ⚠️ 보안 우선이면 여기서도 항상 INVALID_CREDENTIALS로 통일
            // UX 우선이면 필요 시 USER_NOT_FOUND / BAD_PASSWORD로 분기(추천X)
            return error(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "아이디 또는 비밀번호가 올바르지 않습니다.", null);
        } catch (AuthenticationServiceException e) {
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "AUTH_SERVICE_ERROR", "인증 서버 오류가 발생했습니다.", null);
        } catch (Exception e) {
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "UNKNOWN_ERROR", "알 수 없는 오류가 발생했습니다.", null);
        }
    }

    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String code, String message, String field) {
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("error", true);
        resp.put("code", code);        // 프론트는 code로 분기
        resp.put("message", message);  // 사람이 읽는 문구
        if (field != null) resp.put("field", field); // username/password/general
        return ResponseEntity.status(status).body(resp);
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication auth) {
        boolean isAuth = auth != null
                && auth.isAuthenticated()
                && !(auth instanceof AnonymousAuthenticationToken);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("authenticated", isAuth);

        if (isAuth) {
            String username = null;
            Long id = null;
            List<String> roles = Collections.emptyList();

            // 🔹 새로 추가
            String nickname = null;
            String profileImageUrl = null;

            Object principal = auth.getPrincipal();

            if (principal instanceof CustomUserPrincipal p) {
                username = p.getUsername();
                id = p.getId();
                roles = p.getAuthorities() != null
                        ? p.getAuthorities().stream().map(a -> a.getAuthority()).toList()
                        : Collections.emptyList();

                // 🔹 여기서 커스텀 필드 꺼내기
                nickname = p.getNickname();            // 예: Users.nickname
                profileImageUrl = p.getProfileImage();
            } else if (principal instanceof UserDetails ud) {
                username = ud.getUsername();
                roles = ud.getAuthorities() != null
                        ? ud.getAuthorities().stream().map(a -> a.getAuthority()).toList()
                        : Collections.emptyList();
                // UserDetails에는 nickname, profileImage가 없으니 기본값(null) 유지
            } else if (principal != null) {
                username = principal.toString();
            }

            if (username != null) resp.put("username", username);
            if (id != null) resp.put("id", id);
            resp.put("roles", roles);

            // 🔹 nickname: 없으면 username으로 대체도 가능
            if (nickname == null) nickname = username;
            resp.put("nickname", nickname);

            // 🔹 프로필 이미지 URL이 있을 때만 내려주기
            if (profileImageUrl != null && !profileImageUrl.isBlank()) {
                resp.put("profileImage", profileImageUrl);
            }
        }

        return ResponseEntity.ok(resp);
    }


    @GetMapping("/check-username")
    public ResponseEntity<?> checkUsername(@RequestParam("value") String value) {
        authCheckService.validateUsernameFormat(value); // 형식 오류면 400
        boolean available = authCheckService.isUsernameAvailable(value);
        return ResponseEntity.ok(Map.of("available", available));
    }
}
