package com.genc.lmsps.controller;

import com.genc.lmsps.dto.*;
import com.genc.lmsps.service.AuthService;
import com.genc.lmsps.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AuthController — manages user accounts and login.
 *
 * PUBLIC endpoint:
 *   POST /api/auth/login  — returns a JWT token
 *
 * PROTECTED endpoints (need JWT):
 *   POST /api/auth/signup        — ADMIN/REGISTRAR creates a student account
 *   POST /api/auth/users         — ADMIN/REGISTRAR creates any user
 *   POST /api/auth/instructors   — ADMIN creates instructor with course assignments
 *   GET  /api/auth/me            — any logged-in user sees their own profile
 *   GET  /api/auth/my-courses    — instructor sees assigned courses
 *   GET  /api/auth/status        — health check
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService  authService;
    private final SecurityUtils securityUtils;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/signup")
    @PreAuthorize("hasAnyRole('ADMIN','REGISTRAR')")
    public ResponseEntity<ApiResponse<UserProfileResponse>> signup(@Valid @RequestBody SignupRequest request) {
        ProvisionUserRequest provision = new ProvisionUserRequest(
                request.username(), request.password(), request.displayName(), "STUDENT");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Signup successful",
                        authService.createUser(provision, securityUtils.currentUsername())));
    }

    @PostMapping("/users")
    @PreAuthorize("hasAnyRole('ADMIN','REGISTRAR')")
    public ResponseEntity<ApiResponse<UserProfileResponse>> createUser(@Valid @RequestBody ProvisionUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User created",
                        authService.createUser(request, securityUtils.currentUsername())));
    }

    @PostMapping("/instructors")
    @PreAuthorize("hasAnyRole('ADMIN','REGISTRAR')")
    public ResponseEntity<ApiResponse<UserProfileResponse>> createInstructor(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Instructor created", authService.createInstructor(request)));
    }

    @GetMapping("/instructors")
    @PreAuthorize("hasAnyRole('ADMIN','REGISTRAR')")
    public ResponseEntity<ApiResponse<List<InstructorViewResponse>>> getInstructors() {
        return ResponseEntity.ok(ApiResponse.success("Instructors fetched", authService.getAllInstructors()));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileResponse>> me() {
        return ResponseEntity.ok(ApiResponse.success("Current user",
                authService.getUser(securityUtils.currentUsername())));
    }

    @GetMapping("/my-courses")
    @PreAuthorize("hasAnyRole('INSTRUCTOR','FACULTY')")
    public ResponseEntity<ApiResponse<List<String>>> myCourses() {
        return ResponseEntity.ok(ApiResponse.success("Courses fetched",
                authService.getMyCourseCodes(securityUtils.currentUsername())));
    }

    @GetMapping("/status")
    public ResponseEntity<ApiResponse<String>> status() {
        return ResponseEntity.ok(ApiResponse.success("LMSPS Monolith is running", "OK"));
    }
}

