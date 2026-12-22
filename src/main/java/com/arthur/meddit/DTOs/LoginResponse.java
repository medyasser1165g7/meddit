package com.arthur.meddit.DTOs;

import org.springframework.security.core.Authentication;

public record LoginResponse(
        UserResponseDto userResponseDto,
        Authentication authentication
) {}
