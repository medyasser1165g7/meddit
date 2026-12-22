package com.arthur.meddit.DTOs;

import jakarta.validation.constraints.*;

public record LoginRequest(
        @Email @NotNull
        String email,
        @Size(min = 8, max = 32)  @NotBlank
        String password
) {}
