package com.genc.lmsps.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Used when logging in — returns a JWT token
public record LoginRequest(
        @NotBlank String username,
        @NotBlank String password
) {}

