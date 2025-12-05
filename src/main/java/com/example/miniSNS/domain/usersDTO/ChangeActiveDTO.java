package com.example.miniSNS.domain.usersDTO;

import com.example.miniSNS.enums.Active;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class ChangeActiveDTO {
    @NotNull
    private Active active;
}
