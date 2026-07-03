package com.example.bankcards.dto;

public record ErrorResponse(
        int status,
        String message
) {
}
