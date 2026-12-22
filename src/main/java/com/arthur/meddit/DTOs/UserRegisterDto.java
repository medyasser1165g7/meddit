package com.arthur.meddit.DTOs;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record UserRegisterDto(
        @NotNull
        String username,
        @Valid @Email @NotNull
        String email,
        @NotBlank
        @Size(min = 8, max = 32)
        String password
) {}
