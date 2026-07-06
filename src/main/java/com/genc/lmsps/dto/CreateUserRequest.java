package com.genc.lmsps.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

// Admin creates an instructor and assigns course codes
public record CreateUserRequest(

        @NotBlank(message = "user name is required")
        @Size(min = 3, max = 100, message = "user name must be between 3 and 100 characters")
        @Pattern(
                regexp = "^[A-Za-z]+(?:[\\s'-][A-Za-z]+)*$",
                message = "user name can contain only letters, spaces, hyphens, and apostrophes"
        )
        String username,
        @NotBlank @Size(min = 4, max = 80) String password,

        @NotBlank(message = "display name is required")
        @Size(min = 3, max = 100, message = "Full name must be between 3 and 100 characters")
        @Pattern(
                regexp = "^[A-Za-z]+(?:[\\s'-][A-Za-z]+)*$",
                message = "display name can contain only letters, spaces, hyphens, and apostrophes"
        )
        String displayName,
        List<String> courseCodes
) {}

