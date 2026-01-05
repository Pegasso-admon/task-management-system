package com.projectmanagement.taskmanagement.application.service;

import com.projectmanagement.taskmanagement.domain.exception.BusinessRuleViolationException;
import com.projectmanagement.taskmanagement.domain.model.User;
import com.projectmanagement.taskmanagement.domain.model.valueobjects.Email;
import com.projectmanagement.taskmanagement.domain.port.out.UserRepositoryPort;
import com.projectmanagement.taskmanagement.shared.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthService.
 * Tests registration and login logic with mocked dependencies.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("AuthService Tests")
class AuthServiceTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserDetailsService userDetailsService;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-password");
        when(jwtService.generateToken(any(UserDetails.class))).thenReturn("jwt-token");
    }

    @Test
    @DisplayName("Should register new user successfully")
    void shouldRegisterNewUserSuccessfully() {
        when(userRepositoryPort.existsByUsername("newuser")).thenReturn(false);
        when(userRepositoryPort.existsByEmail(any(Email.class))).thenReturn(false);
        when(userRepositoryPort.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(userDetailsService.loadUserByUsername("newuser")).thenReturn(mock(UserDetails.class));

        com.projectmanagement.taskmanagement.domain.model.AuthResult result = authService.register("newuser",
                "user@example.com", "password123");

        assertNotNull(result);
        assertEquals("jwt-token", result.token());
        assertEquals("newuser", result.user().getUsername());
        verify(userRepositoryPort).save(any(User.class));
        verify(passwordEncoder).encode("password123");
    }

    @Test
    @DisplayName("Should throw exception when username already exists")
    void shouldThrowExceptionWhenUsernameAlreadyExists() {
        when(userRepositoryPort.existsByUsername("existinguser")).thenReturn(true);

        assertThrows(BusinessRuleViolationException.class,
                () -> authService.register("existinguser", "user@example.com", "password123"));

        verify(userRepositoryPort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when email already exists")
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        when(userRepositoryPort.existsByUsername("newuser")).thenReturn(false);
        when(userRepositoryPort.existsByEmail(any(Email.class))).thenReturn(true);

        assertThrows(BusinessRuleViolationException.class,
                () -> authService.register("newuser", "existing@example.com", "password123"));

        verify(userRepositoryPort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should login user successfully")
    void shouldLoginUserSuccessfully() {
        UserDetails userDetails = mock(UserDetails.class);
        when(userDetailsService.loadUserByUsername("testuser")).thenReturn(userDetails);

        User mockUser = User.builder().username("testuser").email(Email.of("test@example.com")).build();
        when(userRepositoryPort.findByUsername("testuser")).thenReturn(java.util.Optional.of(mockUser));

        com.projectmanagement.taskmanagement.domain.model.AuthResult result = authService.login("testuser",
                "password123");

        assertNotNull(result);
        assertEquals("jwt-token", result.token());
        assertEquals("testuser", result.user().getUsername());
        verify(authenticationManager).authenticate(
                any(UsernamePasswordAuthenticationToken.class));
    }
}
