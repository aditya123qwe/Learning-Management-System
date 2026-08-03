package com.genc.lmsps.dto;

import jakarta.validation.constraints.*;

public record CourseRequest(
        @NotBlank @Size(max = 20) String courseCode,
        @NotBlank @Size(max = 120) String courseName,
        @NotNull @Min(1) @Max(10) Integer credits,
        @NotNull @Min(1) Integer maxCapacity,
        @Size(max = 255) String prerequisites,
        @Size(max = 1000) String description
) {}

