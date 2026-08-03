package com.genc.lmsps.dto;

import com.genc.lmsps.entity.Student;
import jakarta.validation.constraints.*;

public record StudentRequest(
        @NotBlank @Size(max = 20) String rollNumber,
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Size(max = 100) String program,
        @NotNull @Min(1) @Max(12) Integer semester,
        Student.EnrollmentStatus enrollmentStatus
) {}

