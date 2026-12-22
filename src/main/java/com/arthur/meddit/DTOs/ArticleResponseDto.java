package com.arthur.meddit.DTOs;

import java.time.OffsetDateTime;

public record ArticleResponseDto(
        Long id,
        String title,
        String content,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        String author
) {}
