package com.benefitsync.api.dto;

import com.benefitsync.api.model.Role;

import java.time.Instant;

public record LoginResponse(
        String token,
        Instant expiresAt,
        String username,
        Role role,
        String employeeId,
        String displayName
) {
    @Override
    public String toString() {
        return "LoginResponse[username=" + username + ", role=" + role + ", token=<hidden>]";
    }
}
