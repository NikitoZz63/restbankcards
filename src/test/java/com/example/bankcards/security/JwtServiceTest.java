package com.example.bankcards.security;

import com.example.bankcards.entity.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService(
            "test-jwt-secret-change-me-test-jwt-secret-change-me",
            3600000
    );

    @Test
    void createsValidTokenForUser() {
        AuthenticatedUser user = new AuthenticatedUser(1L, "ivan", "password", Role.USER, true);

        String token = jwtService.generateToken(user);

        assertEquals("ivan", jwtService.extractUsername(token));
        assertTrue(jwtService.isValid(token, user));
    }
}
