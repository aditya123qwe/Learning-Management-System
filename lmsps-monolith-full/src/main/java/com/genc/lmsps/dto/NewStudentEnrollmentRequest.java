package com.genc.lmsps.dto;

import jakarta.validation.constraints.*;

// Register a brand-new student AND enroll them in one step
public record NewStudentEnrollmentRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Size(max = 100) String program,
        @NotNull @Min(1) @Max(12) Integer semester,
        @NotBlank String courseCode
) {}

