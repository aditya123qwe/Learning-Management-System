package com.genc.lmsps.dto;

import java.util.Set;

// Details of a user account returned by the API
public record UserProfileResponse(
        Long id,
        String username,
        String displayName,
        Set<String> authorities,
        Long studentId,
        String teacherId
) {}

