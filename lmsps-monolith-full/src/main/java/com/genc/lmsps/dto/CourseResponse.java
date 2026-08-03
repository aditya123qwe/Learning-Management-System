package com.genc.lmsps.dto;

public record CourseResponse(
        Long courseId,
        String courseCode,
        String courseName,
        Integer credits,
        Integer maxCapacity,
        String prerequisites,
        String description
) {}

