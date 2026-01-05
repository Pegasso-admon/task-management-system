package com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.response;

import lombok.Builder;

import java.util.UUID;

@Builder
public record AuthResponse(
        String token,
        String username,
        String email,
        UUID userId) {
}
