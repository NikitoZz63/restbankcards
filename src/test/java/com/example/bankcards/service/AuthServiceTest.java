package com.example.bankcards.service;

import com.example.bankcards.dto.RegisterRequest;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuthenticationManager authenticationManager;

    @Test
    void registersFirstUserWithEncodedPasswordAndAdminRole() {
        JwtService jwtService = new JwtService(
                "test-jwt-secret-change-me-test-jwt-secret-change-me",
                3600000
        );
        AuthService authService = new AuthService(
                userRepository,
                new BCryptPasswordEncoder(),
                authenticationManager,
                jwtService
        );
        RegisterRequest request = new RegisterRequest("ivan", "password123");

        when(userRepository.existsByUsername(request.username())).thenReturn(false);
        when(userRepository.count()).thenReturn(0L);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        String token = authService.register(request).token();
        assertEquals("ivan", jwtService.extractUsername(token));

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertEquals("ivan", savedUser.getUsername());
        assertEquals(Role.ADMIN, savedUser.getRole());
        assertTrue(new BCryptPasswordEncoder().matches("password123", savedUser.getPassword()));
    }
}
