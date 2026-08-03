# LMSPS Line-by-Line Code Explanation

This file explains the most important flow-driving classes in a line-by-line style.

## 1) `src/main/java/com/genc/lmsps/LmspsApplication.java`

| Line(s) | Explanation |
|---|---|
| 1 | Declares package `com.genc.lmsps`. |
| 3-4 | Imports Spring Boot startup annotations/classes. |
| 6-24 | Class JavaDoc describing what modules are included in this monolith. |
| 25 | `@SpringBootApplication` enables component scanning, auto-configuration, and config support. |
| 26 | Defines main application class. |
| 28 | JVM entry method starts here. |
| 29 | Bootstraps the full Spring container and embedded server. |

## 2) `src/main/java/com/genc/lmsps/config/SecurityConfig.java`

| Line(s) | Explanation |
|---|---|
| 1 | Package declaration for security configuration layer. |
| 3-35 | Imports for Spring Security, JWT encoder/decoder, CORS, crypto key utilities. |
| 36-48 | JavaDoc clarifies access policy: public login/static assets, secured `/api/**`, JWT-based auth. |
| 49-52 | Enables Spring config, web security, and method-level security annotations. |
| 54 | Injects `DatabaseUserDetailsService` for username/password authentication. |
| 56-58 | Constructor wiring for user details service. |
| 60 | Defines the main HTTP security filter chain bean. |
| 62-64 | Disables CSRF (stateless JWT use case) and enables custom CORS config. |
| 65-85 | Authorization rules: allow auth/status/docs/H2; secure `/api/**`; allow all other static paths. |
| 87-89 | Configures JWT resource server and authority conversion logic. |
| 90 | Registers DAO authentication provider for login credential checks. |
| 91-92 | Allows H2 console iframe rendering from same origin. |
| 94 | Returns constructed security filter chain. |
| 97-103 | Configures `DaoAuthenticationProvider` with user details lookup + BCrypt encoder. |
| 105-108 | Exposes `AuthenticationManager` bean used by login service. |
| 110-114 | Exposes BCrypt password encoder bean. |
| 116-125 | Maps JWT `authorities` claim directly to granted authorities without extra prefix. |
| 127-131 | Creates JWT decoder from HMAC secret in properties. |
| 133-137 | Creates JWT encoder using same HMAC secret. |
| 139-149 | Global CORS policy: all origins/methods/headers permitted. |

## 3) `src/main/java/com/genc/lmsps/controller/AuthController.java`

| Line(s) | Explanation |
|---|---|
| 1 | Package declaration for API controller layer. |
| 3-13 | Imports DTOs, service, security helper, validation, Spring web/security classes. |
| 15-28 | JavaDoc describing public/protected auth endpoints. |
| 29 | Marks class as REST controller. |
| 30 | Base URL: `/api/auth`. |
| 31 | Enables constructor injection for final fields. |
| 32 | Enables CORS for all origins. |
| 35-36 | Injects `AuthService` and `SecurityUtils`. |
| 38 | Maps login endpoint. |
| 39-41 | Validates request body and returns JWT response from service. |
| 43-44 | Maps signup endpoint and limits to ADMIN/REGISTRAR roles. |
| 45-47 | Converts `SignupRequest` into a standardized student `ProvisionUserRequest`. |
| 48-51 | Returns 201 Created with created profile. |
| 53-54 | Maps generic user creation endpoint with role restriction. |
| 55-59 | Creates requested user and returns wrapped success payload. |
| 61-62 | Maps instructor creation endpoint with same role restriction. |
| 63-66 | Creates instructor and optional course assignments. |
| 68 | Maps current-user profile endpoint. |
| 69-72 | Resolves caller username from security context and returns profile. |
| 74-75 | Maps instructor/faculty course lookup endpoint with role check. |
| 76-79 | Returns assigned course codes for logged-in instructor/faculty user. |
| 81 | Maps public status endpoint. |
| 82-84 | Returns a simple health message. |

## 4) `src/main/java/com/genc/lmsps/service/EnrollmentService.java`

| Line(s) | Explanation |
|---|---|
| 1 | Package declaration for service layer. |
| 3-15 | Imports DTOs/entities/exceptions/repositories plus collection utilities. |
| 17-23 | JavaDoc: enrollment module logic and monolith-specific direct user provisioning. |
| 24-27 | Marks class as service, constructor-injected, transactional. |
| 29-34 | Injects repositories and password encoder dependencies. |
| 37-49 | `registerStudent`: validates unique roll number, maps request -> entity, persists, returns DTO. |
| 51-53 | Returns all students mapped to response DTOs. |
| 55-57 | Fetches one student by ID and maps to response. |
| 59-62 | Fetches one student by roll number or throws not-found exception. |
| 64-71 | Updates editable student fields and persists. |
| 73-75 | Deletes student by ID after existence validation. |
| 77-79 | Filters students by enrollment status. |
| 81-86 | Resolves all students enrolled in a specific course via enrollment records. |
| 90-102 | `addCourse`: validates unique code, maps request -> course entity, saves, returns DTO. |
| 104-106 | Returns all courses mapped to DTOs. |
| 108-110 | Fetches course by DB ID. |
| 112-114 | Fetches course by business key `courseCode`. |
| 116-124 | Updates mutable course fields and persists. |
| 126-128 | Deletes a course by ID. |
| 132-139 | `enrollInCourse`: fetch student/course and block duplicate enrollment. |
| 141-143 | Saves new `EnrollmentRecord`. |
| 144-149 | Starts auto-provisioning credential flow for student login account. |
| 150-161 | If user missing: generate username and create `ROLE_STUDENT` account with roll-number password. |
| 161-166 | If user exists: reset password/display name and ensure student role is present. |
| 167 | Persists user account changes. |
| 169-173 | Returns enrollment + generated credential details payload. |
| 175-185 | `enrollNewStudent`: validates course, auto-generates roll number, saves student, then reuses `enrollInCourse`. |
| 187-195 | Builds combined profile response of student details + enrolled courses. |
| 197-204 | Returns only enrolled course list for a student. |
| 208-221 | Internal fetch helpers with standardized not-found exceptions. |
| 223-230 | `generateRollNumber`: program-based prefix + zero-padded sequence with uniqueness loop. |
| 232-239 | `abbreviateProgram`: derives initials from program text fallback to `STU`. |
| 241-250 | `generateUsername`: full-name first, then roll-number suffix fallback for uniqueness. |
| 252-260 | DTO mappers for `StudentResponse` and `CourseResponse`. |

## 5) `src/main/java/com/genc/lmsps/service/AuthService.java`

| Line(s) | Explanation |
|---|---|
| 1-22 | Imports DTO/entity/repository/security dependencies and collection utilities. |
| 23-32 | JavaDoc with scope: login, account creation, instructor mapping, profile lookup. |
| 33-36 | Service declaration with constructor injection and transaction boundary. |
| 38-43 | Injected repositories/security/auth components. |
| 44-47 | Central role constants used throughout authorization logic. |
| 50-62 | `login`: authenticate credentials, fetch user, issue JWT, return `AuthResponse`. |
| 65-85 | `createUser`: validate uniqueness, authorize creator, build user, encode password, save profile. |
| 88-114 | `createInstructor`: create instructor account and optional distinct course assignments. |
| 117-120 | Fetches user profile by username. |
| 123-134 | Returns assigned courses for instructor/faculty users only. |
| 138-144 | Maps `AppUser` entity to profile DTO. |
| 146-153 | Maps requested role text to internal authority constant. |
| 155-162 | Enforces who can create what role (admin vs registrar). |

## 6) `src/main/java/com/genc/lmsps/exception/GlobalExceptionHandler.java`

| Line(s) | Explanation |
|---|---|
| 1-10 | Imports API wrapper, HTTP classes, Spring exception types. |
| 12-20 | Class-level JavaDoc explains centralized exception mapping strategy. |
| 23-26 | Handles `BadRequestException` -> HTTP 400 with error payload. |
| 28-31 | Handles `ResourceNotFoundException` -> HTTP 404. |
| 33-36 | Handles `AccessDeniedException` -> HTTP 403. |
| 38-45 | Handles validation failures and returns first field error as HTTP 400. |
| 47-56 | Re-throws `NoResourceFoundException` so static resource requests keep normal 404 handling. |
| 58-61 | Fallback runtime exception handler -> HTTP 400. |
| 63-67 | Generic catch-all handler -> HTTP 500 with message. |

## 7) Request Flow Trace (Practical Example)

### Example: login request

1. `POST /api/auth/login` enters `AuthController.login`.
2. `AuthService.login` authenticates credentials via `AuthenticationManager`.
3. `DatabaseUserDetailsService` loads user details from DB.
4. `JwtService.issueToken` signs token with configured secret.
5. Controller returns `ApiResponse<AuthResponse>`.

### Example: enroll new student

1. `POST /api/enrollment/enrollments/new-student` enters `EnrollmentController.enrollNewStudent`.
2. `EnrollmentService.enrollNewStudent` creates student and calls `enrollInCourse`.
3. `EnrollmentService.enrollInCourse` creates enrollment record.
4. Same service auto-creates/updates `AppUser` for student login.
5. API returns enrollment details + username/password used for first login.

---

If you want, this file can be extended in the same format for all remaining classes under `controller/`, `service/`, `entity/`, and `repository/`.
