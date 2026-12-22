package com.arthur.meddit.DTOs;

import java.time.OffsetDateTime;

public record UserResponseDto(
        Long id,
        String username,
        String role,
        OffsetDateTime createdAt
) {}
