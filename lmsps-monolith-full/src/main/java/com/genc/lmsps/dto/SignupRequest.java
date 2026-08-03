package com.genc.lmsps.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Admin/Registrar creates a student signup
public record SignupRequest(
        @NotBlank @Size(max = 80) String username,
        @NotBlank @Size(min = 4, max = 80) String password,
        @NotBlank @Size(max = 100) String displayName
) {}

