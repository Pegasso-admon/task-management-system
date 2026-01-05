package com.projectmanagement.taskmanagement.infrastructure.adapter.out.security;

import com.projectmanagement.taskmanagement.domain.model.User;
import com.projectmanagement.taskmanagement.domain.port.out.CurrentUserPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@Slf4j
@lombok.RequiredArgsConstructor
public class CurrentUserAdapter implements CurrentUserPort {

    private final com.projectmanagement.taskmanagement.domain.port.out.UserRepositoryPort userRepositoryPort;

    @Override
    public Optional<User> getCurrentUser() {
        org.springframework.security.core.Authentication authentication = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() ||
                authentication instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) {
            return Optional.empty();
        }

        String username = null;
        Object principal = authentication.getPrincipal();

        if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
            username = ((org.springframework.security.core.userdetails.UserDetails) principal).getUsername();
        } else if (principal instanceof String) {
            username = (String) principal;
        }

        if (username == null) {
            return Optional.empty();
        }

        return userRepositoryPort.findByUsername(username);
    }

    @Override
    public UUID getCurrentUserId() {
        return getCurrentUser()
                .map(User::getId)
                .orElse(null);
    }

    @Override
    public boolean isAuthenticated() {
        org.springframework.security.core.Authentication authentication = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated() &&
                !(authentication instanceof org.springframework.security.authentication.AnonymousAuthenticationToken);
    }

    @Override
    public boolean hasRole(String role) {
        org.springframework.security.core.Authentication authentication = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication();

        if (authentication == null)
            return false;

        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(role) || a.getAuthority().equals("ROLE_" + role));
    }
}
