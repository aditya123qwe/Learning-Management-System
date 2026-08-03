package com.genc.lmsps.dto;

import java.util.List;

// Instructor account details with assigned courses for enrollment module table.
public record InstructorViewResponse(
        Long id,
        String teacherId,
        String username,
        String displayName,
        List<String> courseCodes
) {}

