package com.capg.identity.service;

import com.capg.identity.dto.LoginRequest;
import com.capg.identity.dto.RegisterRequest;
import com.capg.identity.entity.Role;
import com.capg.identity.entity.User;
import com.capg.identity.exception.BadRequestException;
import com.capg.identity.repository.UserRepository;
import com.capg.identity.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private AuthenticationManager authenticationManager;
    private JwtUtil jwtUtil;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = Mockito.mock(UserRepository.class);
        passwordEncoder = Mockito.mock(PasswordEncoder.class);
        authenticationManager = Mockito.mock(AuthenticationManager.class);
        jwtUtil = Mockito.mock(JwtUtil.class);

        authService = new AuthService(userRepository, passwordEncoder, authenticationManager, jwtUtil);
    }

    @Test
    void register_shouldCreateUserAndReturnToken() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("John Doe");
        request.setEmail("john@example.com");
        request.setPassword("password");
        request.setRole(Role.CUSTOMER);

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encoded");

        User saved = User.builder()
                .id(1L)
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password("encoded")
                .role(request.getRole())
                .active(true)
                .build();

        when(userRepository.save(any(User.class))).thenReturn(saved);
        when(jwtUtil.generateToken(saved)).thenReturn("jwt-token");

        var response = authService.register(request);

        assertNotNull(response);
        assertEquals("jwt-token", response.getAccessToken());
        assertEquals(saved.getId(), response.getUserId());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_shouldFailWhenEmailExists() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("existing@example.com");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThrows(BadRequestException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void login_shouldAuthenticateAndReturnToken() {
        LoginRequest request = new LoginRequest();
        request.setEmail("john@example.com");
        request.setPassword("password");

        Authentication auth = new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword());
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(auth);

        User user = User.builder()
                .id(1L)
                .fullName("John Doe")
                .email(request.getEmail())
                .password("encoded")
                .role(Role.CUSTOMER)
                .active(true)
                .build();

        when(userRepository.findByEmail(eq(request.getEmail()))).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken(user)).thenReturn("jwt-token");

        var response = authService.login(request);

        assertNotNull(response);
        assertEquals("jwt-token", response.getAccessToken());
        assertEquals(user.getId(), response.getUserId());
    }

    @Test
    void login_shouldFailForInactiveUser() {
        LoginRequest request = new LoginRequest();
        request.setEmail("john@example.com");
        request.setPassword("password");

        Authentication auth = new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword());
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(auth);

        User user = User.builder()
                .id(1L)
                .fullName("John Doe")
                .email(request.getEmail())
                .password("encoded")
                .role(Role.CUSTOMER)
                .active(false)
                .build();

        when(userRepository.findByEmail(eq(request.getEmail()))).thenReturn(Optional.of(user));

        assertThrows(BadRequestException.class, () -> authService.login(request));
    }
}

