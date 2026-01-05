package com.projectmanagement.taskmanagement.domain.model;

import com.projectmanagement.taskmanagement.domain.model.valueobjects.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private UUID id;
    private String username;
    private Email email;
    private String password;
    private String role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public void updateEmail(Email newEmail) {
        this.email = newEmail;
        this.updatedAt = LocalDateTime.now();
    }

    public void updatePassword(String newPassword) {
        this.password = newPassword;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean hasRole(String requiredRole) {
        return this.role != null && this.role.equals(requiredRole);
    }
}
