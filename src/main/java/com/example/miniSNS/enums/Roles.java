package com.example.miniSNS.enums;

import lombok.Getter;

@Getter
public enum Roles {
    ROLE_USER("일반 사용자"),
    ROLE_ADMIN("관리자");

    private final String label;

    Roles(String label) {
        this.label = label;
    }
}
