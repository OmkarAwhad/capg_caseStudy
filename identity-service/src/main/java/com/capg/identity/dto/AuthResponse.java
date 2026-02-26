package com.capg.identity.dto;

import com.capg.identity.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class AuthResponse {

    private final String accessToken;
    private final Long userId;
    private final String fullName;
    private final String email;
    private final Role role;
}

