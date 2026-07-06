package com.genc.lmsps.dto;

import jakarta.validation.constraints.*;

public record CourseRequest(

        @NotBlank(message = "Course code is required")
        @Size(min = 3, max = 20, message = "Course code must be between 3 and 20 characters")
        @Pattern(
                regexp = "^[A-Za-z0-9]+$",
                message = "Course code must contain only letters and numbers"
        )
        String courseCode,

        @NotBlank(message = "Course name is required")
        @Size(min = 3, max = 120, message = "Course name must be between 3 and 120 characters")
        @Pattern(
                regexp = "^[A-Za-z][A-Za-z ]*$",
                message = "Course name must start with a letter and contain only letters and spaces"
        )
        String courseName,

        @NotNull(message = "Credits are required")
        @Min(value = 1, message = "Credits must be at least 1")
        @Max(value = 10, message = "Credits cannot exceed 10")
        Integer credits,

        @NotNull(message = "Maximum capacity is required")
        @Min(value = 1, message = "Maximum capacity must be at least 1")
        @Max(value = 500, message = "Maximum capacity cannot exceed 500")
        Integer maxCapacity,

        @Size(max = 255, message = "Prerequisites cannot exceed 255 characters")
        String prerequisites,

        @Size(max = 1000, message = "Descriptioncannot exceed 800 characters")
        String description

) {}