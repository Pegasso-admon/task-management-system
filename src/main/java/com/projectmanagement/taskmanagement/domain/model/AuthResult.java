package com.projectmanagement.taskmanagement.domain.model;

public record AuthResult(
        String token,
        User user) {
}
