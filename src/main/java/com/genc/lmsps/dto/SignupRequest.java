package com.genc.lmsps.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Admin/Registrar creates a student signup
public record SignupRequest(
        @NotBlank(message = "username is required")
        @Size(min = 3, max = 100, message = "username must be between 3 and 100 characters")
        @Pattern(
                regexp = "^[A-Za-z]+(?:[\\s'-][A-Za-z]+)*$",
                message = "username can contain only letters, spaces, hyphens, and apostrophes"
        ) String username,
        @NotBlank @Size(min = 4, max = 80) String password,
        @NotBlank(message = "display name is required")
        @Size(min = 3, max = 100, message = "display name must be between 3 and 100 characters")
        @Pattern(
                regexp = "^[A-Za-z]+(?:[\\s'-][A-Za-z]+)*$",
                message = "display name can contain only letters, spaces, hyphens, and apostrophes"
        ) String displayName
) {}