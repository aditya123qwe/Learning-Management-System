package com.genc.lmsps.dto;

// Returned when a student is enrolled — includes auto-provisioned login credentials
public record EnrollmentWithCredentialsResponse(
        Long enrollmentId,
        Long studentId,
        String rollNumber,
        String fullName,
        String courseCode,
        String username,
        String password,
        boolean autoProvisioned
) {}

