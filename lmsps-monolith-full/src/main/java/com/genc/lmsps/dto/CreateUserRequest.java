package com.genc.lmsps.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

// Admin creates an instructor and assigns course codes
public record CreateUserRequest(
        @NotBlank @Size(max = 80) String username,
        @NotBlank @Size(min = 4, max = 80) String password,
        @NotBlank @Size(max = 100) String displayName,
        List<String> courseCodes
) {}

