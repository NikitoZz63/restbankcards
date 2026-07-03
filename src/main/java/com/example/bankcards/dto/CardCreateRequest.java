package com.example.bankcards.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CardCreateRequest(
        @NotNull
        Long userId,

        @NotBlank
        @Pattern(regexp = "\\d{16}")
        String cardNumber,

        @NotBlank
        @Size(max = 150)
        String owner,

        @NotNull
        @Future
        LocalDate expirationDate,

        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 17, fraction = 2)
        BigDecimal balance
) {
}
