package com.example.miniSNS.enums;

public enum AlarmType {
    FOLLOWED,   // 누가 나를 팔로우함
    POSTED,     // 내가 팔로우한 사람이 글을 올림 or 내 글 관련 이벤트
    MESSAGE,    // 쪽지/DM
    COMMENT,    // 내 글에 댓글
    LIKED,
}
