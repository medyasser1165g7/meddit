package com.arthur.meddit.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ArticleDto(
        @NotBlank @Size(max = 160) String title,
        @NotBlank @Size(max = 30000) String content
) {}
