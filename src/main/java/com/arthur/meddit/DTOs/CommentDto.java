package com.arthur.meddit.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentDto(@NotBlank @Size(max = 5000) String content) {}
