package com.genc.lmsps.dto;

import com.genc.lmsps.entity.Student;

public record StudentResponse(
        Long studentId,
        String rollNumber,
        String fullName,
        String program,
        Integer semester,
        Student.EnrollmentStatus enrollmentStatus
) {}

