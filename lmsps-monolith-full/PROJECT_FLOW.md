# LMSPS Project Flow and Module Explanation

## 1) End-to-End Project Flow

This monolith follows a layered request flow:

1. Client (browser or API tool) calls an endpoint under `/api/**`.
2. `SecurityConfig` checks whether endpoint is public or needs JWT.
3. If protected, Spring Security validates the bearer token.
4. Controller receives the request and delegates business logic to a service.
5. Service validates input/business rules and talks to repositories.
6. Repository performs DB operations on entity tables.
7. Service builds response DTO or entity response.
8. Controller returns `ResponseEntity` (usually wrapped in `ApiResponse`).
9. If errors occur, `GlobalExceptionHandler` maps them into structured responses.

## 2) High-Level Architecture

- **Entry point:** `src/main/java/com/genc/lmsps/LmspsApplication.java`
- **Configuration:** `src/main/java/com/genc/lmsps/config/`
- **Security/JWT:** `src/main/java/com/genc/lmsps/security/`
- **Controllers (API layer):** `src/main/java/com/genc/lmsps/controller/`
- **Services (business logic):** `src/main/java/com/genc/lmsps/service/`
- **Entities (DB model):** `src/main/java/com/genc/lmsps/entity/`
- **Repositories (DB access):** `src/main/java/com/genc/lmsps/repository/`
- **DTOs (request/response contracts):** `src/main/java/com/genc/lmsps/dto/`
- **Error handling:** `src/main/java/com/genc/lmsps/exception/`
- **Frontend static pages:** `src/main/resources/static/`

## 3) Module-by-Module Explanation

### A. Auth Module (`/api/auth`)
**Main classes:**
- `src/main/java/com/genc/lmsps/controller/AuthController.java`
- `src/main/java/com/genc/lmsps/service/AuthService.java`
- `src/main/java/com/genc/lmsps/security/JwtService.java`
- `src/main/java/com/genc/lmsps/security/DatabaseUserDetailsService.java`

**What it does:**
- Login and JWT token issuing.
- User provisioning for student/instructor roles.
- Current user profile and instructor course retrieval.

**Typical flow:**
- `POST /api/auth/login` -> `AuthController.login` -> `AuthService.login` -> token from `JwtService`.

### B. Enrollment Module (`/api/enrollment`)
**Main classes:**
- `src/main/java/com/genc/lmsps/controller/EnrollmentController.java`
- `src/main/java/com/genc/lmsps/service/EnrollmentService.java`

**What it does:**
- Student CRUD.
- Course CRUD.
- Enrollment records.
- New student creation + enrollment in one API.
- Auto-provisions login credentials for enrolled students.

**Typical flow:**
- `POST /api/enrollment/enrollments/new-student` -> create student -> enroll -> auto-create `AppUser` if missing.

### C. Schedule Module (`/api/schedule`)
**Main classes:**
- `src/main/java/com/genc/lmsps/controller/ScheduleController.java`
- `src/main/java/com/genc/lmsps/service/ScheduleService.java`

**What it does:**
- Create/manage class schedules.
- Conflict validation for room and timeslot overlap.

### D. Content Module (`/api/content`)
**Main classes:**
- `src/main/java/com/genc/lmsps/controller/ContentController.java`
- `src/main/java/com/genc/lmsps/service/ContentService.java`

**What it does:**
- Upload/read/delete course materials.
- Submit/evaluate assignments.
- Download file payloads (base64 decode to bytes).
- Applies simulated plagiarism scoring.

### E. Assessment Module (`/api/assessment`)
**Main classes:**
- `src/main/java/com/genc/lmsps/controller/AssessmentController.java`
- `src/main/java/com/genc/lmsps/service/AssessmentService.java`

**What it does:**
- Schedule exams.
- Record and publish exam results.
- Compute grade and GPA from marks/max-marks.
- Enriches result with student name from DB.

### F. Attendance Module (`/api/attendance`)
**Main classes:**
- `src/main/java/com/genc/lmsps/controller/AttendanceController.java`
- `src/main/java/com/genc/lmsps/service/AttendanceService.java`

**What it does:**
- Mark/update attendance records.
- Compute attendance percentage.
- Flag at-risk students (< 75%).
- Generate course-wise attendance report per student.

## 4) Shared/Cross-Cutting Modules

### Security and Access Control
- `src/main/java/com/genc/lmsps/config/SecurityConfig.java`
- `src/main/java/com/genc/lmsps/security/SecurityUtils.java`

Responsibilities:
- Configure public vs protected endpoints.
- JWT decoder/encoder setup.
- Role extraction from JWT `authorities` claim.

### Bootstrapping
- `src/main/java/com/genc/lmsps/config/BootstrapUserConfig.java`

Responsibilities:
- Creates default `admin123/admin123` user if absent.

### Exception Handling
- `src/main/java/com/genc/lmsps/exception/GlobalExceptionHandler.java`

Responsibilities:
- Uniform API error responses for validation, not-found, denied, and runtime exceptions.

## 5) Data Layer Overview

### Entities
Located in `src/main/java/com/genc/lmsps/entity/`.
Examples: `AppUser`, `Student`, `Course`, `EnrollmentRecord`, `ClassSchedule`, `CourseMaterial`, `AssignmentSubmission`, `Exam`, `ExamResult`, `AttendanceRecord`, `InstructorCourseAssignment`.

### Repositories
Located in `src/main/java/com/genc/lmsps/repository/`.
Each repository extends Spring Data JPA repositories and exposes query methods like:
- `findByCourseCode(...)`
- `findByStudentId(...)`
- `existsBy...(...)`
- custom aggregate/count methods for attendance stats.

### DTOs
Located in `src/main/java/com/genc/lmsps/dto/`.
They define clean request and response contracts such as:
- auth (`LoginRequest`, `AuthResponse`, `UserProfileResponse`)
- enrollment (`StudentRequest`, `CourseRequest`, `EnrollmentRequest`)
- wrapper (`ApiResponse<T>`)

## 6) Frontend Module (Static UI)

Located in `src/main/resources/static/`:
- `login.html`, `index.html`
- module pages (`pages/*.html`)
- styles/scripts (`css/style.css`, `js/app.js`)

Purpose:
- Lightweight UI that calls backend APIs directly.
- Served by Spring Boot as static resources.

## 7) Configuration and Runtime

Main config file:
- `src/main/resources/application.properties`

Contains:
- server port (`8075`)
- datasource settings (MySQL active, H2 console enabled)
- JWT secret + TTL
- Swagger UI paths
- static resource locations

## 8) Test Coverage in Current Project

- `src/test/java/com/genc/lmsps/AuthControllerTest.java`
  - Verifies default admin login returns JWT.
- `src/test/java/com/genc/lmsps/EnrollmentFlowTest.java`
  - Verifies login -> course creation -> new student enrollment flow.

## 9) Summary of the Monolith Design

- All modules are in one deployable Spring Boot app.
- Modules interact through direct Java/service calls instead of HTTP between services.
- This reduces infra complexity while preserving functional boundaries by package/module.
