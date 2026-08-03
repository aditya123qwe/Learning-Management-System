package com.genc.lmsps.service;

import com.genc.lmsps.dto.*;
import com.genc.lmsps.entity.AppUser;
import com.genc.lmsps.entity.InstructorCourseAssignment;
import com.genc.lmsps.exception.BadRequestException;
import com.genc.lmsps.exception.ResourceNotFoundException;
import com.genc.lmsps.repository.AppUserRepository;
import com.genc.lmsps.repository.InstructorCourseAssignmentRepository;
import com.genc.lmsps.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * AuthService handles all user account operations:
 *   - login (returns JWT token)
 *   - signup / createUser (admin creates accounts)
 *   - createInstructor (admin creates instructor and assigns courses)
 *   - getUser (fetch current user profile)
 *   - getMyCourseCodes (instructor's assigned courses)
 *
 * MONOLITH DIFFERENCE: no HTTP call to another service — all data is in the same DB.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final InstructorCourseAssignmentRepository instructorCourseAssignmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    private static final String ROLE_ADMIN       = "ROLE_ADMIN";
    private static final String ROLE_REGISTRAR   = "ROLE_REGISTRAR";
    private static final String ROLE_INSTRUCTOR  = "ROLE_INSTRUCTOR";
    private static final String ROLE_STUDENT     = "ROLE_STUDENT";

    /** Login: verify credentials, issue JWT. */
    public ApiResponse<AuthResponse> login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        AppUser user = appUserRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        JwtService.TokenPayload payload = jwtService.issueToken(user);
        AuthResponse response = new AuthResponse(
                payload.token(), "Bearer", payload.expiresAtEpochSeconds(), toResponse(user)
        );
        return ApiResponse.success("Login successful", response);
    }

    /** Admin/Registrar creates any user role. */
    public UserProfileResponse createUser(ProvisionUserRequest request, String creatorUsername) {
        if (appUserRepository.existsByUsername(request.username())) {
            throw new BadRequestException("Username already exists");
        }
        String authority = toAuthority(request.role().trim().toUpperCase(Locale.ROOT));
        AppUser creator = appUserRepository.findByUsername(creatorUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Creator not found"));
        ensureCreationAllowed(creator.getAuthorities(), authority);

        String normalized = request.username().trim();
        AppUser.AppUserBuilder builder = AppUser.builder()
                .username(normalized)
                .password(passwordEncoder.encode(request.password()))
                .displayName(request.displayName().trim())
                .authorities(Set.of(authority))
                .enabled(true);
        if (ROLE_INSTRUCTOR.equals(authority)) {
            builder.teacherId(normalized.toUpperCase(Locale.ROOT));
        }
        return toResponse(appUserRepository.save(builder.build()));
    }

    /** Admin creates an instructor and assigns courses at the same time. */
    public UserProfileResponse createInstructor(CreateUserRequest request) {
        if (appUserRepository.existsByUsername(request.username())) {
            throw new BadRequestException("Username already exists");
        }
        String teacherId = request.username().trim().toUpperCase(Locale.ROOT);
        AppUser user = AppUser.builder()
                .username(request.username().trim())
                .password(passwordEncoder.encode(request.password()))
                .displayName(request.displayName().trim())
                .teacherId(teacherId)
                .authorities(Set.of(ROLE_INSTRUCTOR))
                .enabled(true)
                .build();
        appUserRepository.save(user);

        if (request.courseCodes() != null) {
            List<InstructorCourseAssignment> assignments = request.courseCodes().stream()
                    .filter(c -> c != null && !c.isBlank())
                    .map(c -> new InstructorCourseAssignment(null, teacherId, c.trim().toUpperCase(Locale.ROOT)))
                    .distinct()
                    .toList();
            if (!assignments.isEmpty()) {
                instructorCourseAssignmentRepository.saveAll(assignments);
            }
        }
        return toResponse(user);
    }

    /** Return profile of any user by username. */
    public UserProfileResponse getUser(String username) {
        return toResponse(appUserRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found")));
    }

    /** Return the course codes assigned to the logged-in instructor. */
    public List<String> getMyCourseCodes(String username) {
        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        boolean isInstructor = user.getAuthorities() != null &&
                (user.getAuthorities().contains(ROLE_INSTRUCTOR) || user.getAuthorities().contains("ROLE_FACULTY"));
        if (!isInstructor) return List.of();
        String teacherKey = user.getTeacherId() != null ? user.getTeacherId() : user.getUsername();
        return instructorCourseAssignmentRepository.findByTeacherIdIgnoreCase(teacherKey).stream()
                .map(InstructorCourseAssignment::getCourseCode)
                .filter(code -> code != null && !code.isBlank())
                .map(code -> code.trim().toUpperCase(Locale.ROOT))
                .distinct()
                .toList();
    }

    /** Return all instructor accounts with their course assignments. */
    public List<InstructorViewResponse> getAllInstructors() {
        Map<String, List<String>> coursesByTeacherId = instructorCourseAssignmentRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        assignment -> assignment.getTeacherId() == null
                                ? ""
                                : assignment.getTeacherId().trim().toUpperCase(Locale.ROOT),
                        Collectors.mapping(InstructorCourseAssignment::getCourseCode,
                                Collectors.collectingAndThen(Collectors.toSet(), set -> set.stream().sorted().toList()))));

        return appUserRepository.findAll().stream()
                .filter(this::isInstructorAccount)
                .map(user -> {
                    String teacherKey = user.getTeacherId() == null
                            ? user.getUsername().trim().toUpperCase(Locale.ROOT)
                            : user.getTeacherId().trim().toUpperCase(Locale.ROOT);
                    return new InstructorViewResponse(
                            user.getId(),
                            user.getTeacherId(),
                            user.getUsername(),
                            user.getDisplayName(),
                            coursesByTeacherId.getOrDefault(teacherKey, List.of()));
                })
                .sorted((a, b) -> String.valueOf(a.displayName()).compareToIgnoreCase(String.valueOf(b.displayName())))
                .toList();
    }

    // --- helpers ---

    private UserProfileResponse toResponse(AppUser user) {
        return new UserProfileResponse(
                user.getId(), user.getUsername(), user.getDisplayName(),
                user.getAuthorities() == null ? Set.of() : Set.copyOf(user.getAuthorities()),
                user.getStudentId(), user.getTeacherId()
        );
    }

    private String toAuthority(String role) {
        return switch (role) {
            case "REGISTRAR"  -> ROLE_REGISTRAR;
            case "INSTRUCTOR" -> ROLE_INSTRUCTOR;
            case "STUDENT"    -> ROLE_STUDENT;
            default -> throw new BadRequestException("Unsupported role: " + role);
        };
    }

    private void ensureCreationAllowed(Set<String> creatorAuthorities, String targetAuthority) {
        Set<String> auth = creatorAuthorities == null ? Set.of() : creatorAuthorities;
        boolean isAdmin     = auth.contains(ROLE_ADMIN);
        boolean isRegistrar = auth.contains(ROLE_REGISTRAR);
        if (isAdmin     && Set.of(ROLE_REGISTRAR, ROLE_INSTRUCTOR, ROLE_STUDENT).contains(targetAuthority)) return;
        if (isRegistrar && Set.of(ROLE_INSTRUCTOR, ROLE_STUDENT).contains(targetAuthority)) return;
        throw new BadRequestException("You are not allowed to create this type of account");
    }

    private boolean isInstructorAccount(AppUser user) {
        Set<String> auth = user.getAuthorities() == null ? Set.of() : user.getAuthorities();
        return auth.contains(ROLE_INSTRUCTOR) || auth.contains("ROLE_FACULTY");
    }
}

