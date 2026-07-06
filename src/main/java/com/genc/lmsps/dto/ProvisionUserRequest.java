package com.genc.lmsps.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Admin/Registrar creates any role: STUDENT, REGISTRAR, INSTRUCTOR
public record ProvisionUserRequest(

        @NotBlank(message = "username is required")
        @Size(min = 3, max = 100, message = "username must be between 3 and 100 characters")
        @Pattern(
                regexp = "^[A-Za-z]+(?:[\\s'-][A-Za-z]+)*$",
                message = "username can contain only letters, spaces, hyphens, and apostrophes"
        )
        String username,
        @NotBlank @Size(min = 4, max = 80) String password,

        @NotBlank(message = "display Name is required")
        @Size(min = 3, max = 100, message = "display name must be between 3 and 100 characters")
        @Pattern(
                regexp = "^[A-Za-z]+(?:[\\s'-][A-Za-z]+)*$",
                message = "display name can contain only letters, spaces, hyphens, and apostrophes"
        )
        String displayName,
        @NotBlank @Size(max = 20) String role
) {}

