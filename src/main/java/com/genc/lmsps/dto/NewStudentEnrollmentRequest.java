package com.genc.lmsps.dto;

import jakarta.validation.constraints.*;

// Register a brand-new student AND enroll them in one step
public record NewStudentEnrollmentRequest(

        @NotBlank(message = "Full name is required")
        @Size(min = 3, max = 100, message = "Full name must be between 3 and 100 characters")
        @Pattern(
                regexp = "^[A-Za-z]+(?:[\\s'-][A-Za-z]+)*$",
                message = "Full name can contain only letters, spaces, hyphens, and apostrophes"
        )
        String fullName,

        @NotBlank @Size(max = 100) String program,
        @NotNull @Min(1) @Max(12) Integer semester,
        @NotBlank String courseCode
) {}

