package com.example.bankcards.dto;

import com.example.bankcards.entity.Role;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String username,
        Role role,
        Boolean enabled,
        LocalDateTime createdAt
) {
}
