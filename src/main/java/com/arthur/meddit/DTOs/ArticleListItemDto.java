package com.arthur.meddit.DTOs;

import java.time.OffsetDateTime;

public record ArticleListItemDto(
        Long id,
        String title,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        String author
) {}
