package com.genc.lmsps.dto;

// Shared API response wrapper used by all controllers.
// success  — was the operation OK?
// message  — human-readable explanation
// data     — the actual result payload (can be null)
public record ApiResponse<T>(boolean success, String message, T data) {

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null);
    }
}

