package com.genc.lmsps.dto;

// Returned after successful login
public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresAtEpochSeconds,
        UserProfileResponse user
) {}

