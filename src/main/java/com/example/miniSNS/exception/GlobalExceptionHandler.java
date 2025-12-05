package com.example.miniSNS.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleIllegalArgument(IllegalArgumentException e) {
        String msg = e.getMessage() == null ? "잘못된 요청입니다." : e.getMessage();
        // 간단히 필드 추정 (원하면 코드/필드 분기 더 정교하게)
        String field = msg.contains("아이디") ? "username" :
                msg.contains("이메일") ? "email" : "general";
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "error", true,
                "code", field.equals("username") ? "INVALID_USERNAME_FORMAT" :
                        field.equals("email")    ? "INVALID_EMAIL_FORMAT" :
                                "INVALID_INPUT",
                "message", msg,
                "field", field
        ));
    }
}