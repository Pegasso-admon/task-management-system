package com.projectmanagement.taskmanagement.application.service;

import com.projectmanagement.taskmanagement.domain.exception.BusinessRuleViolationException;
import com.projectmanagement.taskmanagement.domain.model.User;
import com.projectmanagement.taskmanagement.domain.model.valueobjects.Email;
import com.projectmanagement.taskmanagement.domain.port.out.UserRepositoryPort;
import com.projectmanagement.taskmanagement.shared.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Service for handling user authentication operations.
 * Manages user registration and login with JWT token generation.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class AuthService implements com.projectmanagement.taskmanagement.domain.port.in.AuthUseCase {

    private final UserRepositoryPort userRepositoryPort;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    /**
     * Registers a new user in the system.
     *
     * @param username the username
     * @param email    the email address
     * @param password the plain text password
     * @return JWT token for the registered user
     * @throws BusinessRuleViolationException if username or email already exists
     */
    public com.projectmanagement.taskmanagement.domain.model.AuthResult register(String username, String email,
            String password) {
        Email emailVO = Email.of(email);

        if (userRepositoryPort.existsByUsername(username)) {
            throw new BusinessRuleViolationException("Username already exists: " + username);
        }

        if (userRepositoryPort.existsByEmail(emailVO)) {
            throw new BusinessRuleViolationException("Email already exists: " + email);
        }

        User user = User.builder()
                .id(UUID.randomUUID())
                .username(username)
                .email(emailVO)
                .password(passwordEncoder.encode(password))
                .role("USER")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        user = userRepositoryPort.save(user);

        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        String token = jwtService.generateToken(userDetails);

        return new com.projectmanagement.taskmanagement.domain.model.AuthResult(token, user);
    }

    /**
     * Authenticates a user and generates a JWT token.
     *
     * @param username the username
     * @param password the plain text password
     * @return AuthResult for the authenticated user
     */
    public com.projectmanagement.taskmanagement.domain.model.AuthResult login(String username, String password) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password));

        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        String token = jwtService.generateToken(userDetails);

        User user = userRepositoryPort.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        return new com.projectmanagement.taskmanagement.domain.model.AuthResult(token, user);
    }
}
