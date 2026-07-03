package com.example.bankcards.service;

import com.example.bankcards.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CardNumberServiceTest {

    private final CardNumberService service = new CardNumberService("test-card-secret-change-me-test-card-secret-change-me");

    @Test
    void extractsLastFourDigitsAndMasksNumber() {
        String lastFourDigits = service.lastFourDigits("1234567812345678");

        assertEquals("5678", lastFourDigits);
        assertEquals("**** **** **** 5678", service.mask(lastFourDigits));
    }

    @Test
    void encryptsCardNumberWithoutReturningPlainText() {
        String encrypted = service.encrypt("1234567812345678");

        assertNotEquals("1234567812345678", encrypted);
    }

    @Test
    void rejectsInvalidCardNumber() {
        assertThrows(BadRequestException.class, () -> service.encrypt("1234"));
        assertThrows(BadRequestException.class, () -> service.lastFourDigits("1234"));
        assertThrows(BadRequestException.class, () -> service.mask("abcd"));
    }
}
