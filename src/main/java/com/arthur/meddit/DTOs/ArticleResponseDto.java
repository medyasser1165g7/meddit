package com.arthur.meddit.DTOs;

import com.arthur.meddit.Entities.User;

import java.time.OffsetDateTime;

public record ArticleResponseDto(
        Long id,
        String title,
        String content,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        String user
) {}
