package com.example.bankcards.dto;

import com.example.bankcards.entity.CardStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CardResponse(
        Long id,
        Long userId,
        String maskedNumber,
        String owner,
        LocalDate expirationDate,
        CardStatus status,
        BigDecimal balance,
        Boolean blockRequested
) {
}
