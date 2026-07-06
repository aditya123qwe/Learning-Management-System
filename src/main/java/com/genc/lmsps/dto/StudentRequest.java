package com.genc.lmsps.dto;

import com.genc.lmsps.entity.Student;
import jakarta.validation.constraints.*;

public record StudentRequest(
        @NotBlank @Size(max = 20) String rollNumber,
        @NotBlank(message = "Full name is required")
        @Size(min = 3, max = 100, message = "Full name must be between 3 and 100 characters")
        @Pattern(
                regexp = "^[A-Za-z]+(?:[\\s'-][A-Za-z]+)*$",
                message = "Full name can contain only letters, spaces, hyphens, and apostrophes"
        )
        String fullName,
        @NotBlank @Size(max = 100) String program,
        @NotNull @Min(1) @Max(12) Integer semester,
        Student.EnrollmentStatus enrollmentStatus
) {}

