package com.example.miniSNS.enums;

import lombok.Getter;

@Getter
public enum Active {
    ACTIVE("활성"),
    INACTIVE("비활성");

    private final String label;

    Active(String label) {
        this.label = label;
    }

    public Active toggle() {
        return this == ACTIVE ? INACTIVE : ACTIVE;
    }
}
