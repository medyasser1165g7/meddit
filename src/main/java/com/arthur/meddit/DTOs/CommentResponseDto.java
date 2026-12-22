package com.arthur.meddit.DTOs;

import java.time.OffsetDateTime;

public record CommentResponseDto(
        Long id,
        String content,
        OffsetDateTime createdAt,
        String author,
        Long articleId
) {}
