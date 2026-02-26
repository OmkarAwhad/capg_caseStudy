package com.capg.identity.dto;

import com.capg.identity.entity.Role;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminUserSummary {

    private Long id;
    private String fullName;
    private String email;
    private Role role;
    private boolean active;
}

