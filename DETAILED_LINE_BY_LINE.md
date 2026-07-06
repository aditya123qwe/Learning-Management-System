# Detailed Line-by-Line Explanations (Controllers, Services, Entities)

This file expands the beginner-friendly explanations for controllers, services, and entities in the project. Each section highlights important lines, why they exist, and common pitfalls.

---

## Controllers

### EnrollmentController (src/main/java/com/genc/lmsps/controller/EnrollmentController.java)

Purpose: Handle HTTP requests related to students, courses and enrollments.

Key annotations:
- @RestController: class returns JSON responses.
- @RequestMapping("/api/enrollment"): base URL.
- @RequiredArgsConstructor: Lombok generates constructor for final fields (enrollmentService).
- @CrossOrigin(origins = "*"): allows browser CORS for all origins (relax for dev).

Important endpoints (what each does):
- POST /students: registerStudent
  - @PreAuthorize restricts to ADMIN/REGISTRAR.
  - Uses @Valid and @RequestBody: Spring validates StudentRequest DTO fields before calling service.
  - Returns 201 Created with StudentResponse inside ApiResponse.

- GET /students: getAllStudents
  - Returns a list of StudentResponse. Useful for UI list pages.

- GET /students/{id}: getStudentById
  - @PathVariable maps {id} from URL to method parameter.

- GET /students/roll/{rollNumber}: getStudentByRoll
  - Business lookup by roll number, case-sensitive per repository implementation.

- PUT /students/{id}: updateStudent
  - Reuses StudentRequest DTO to update existing fields.

- DELETE /students/{id}: deleteStudent
  - Restricted to ADMIN. Service deletes dependent records first to avoid FK issues.

- GET /students/status/{status}: getStudentsByStatus
  - Note: Path variable binds to Student.EnrollmentStatus enum directly (Spring will convert string to enum).

Course endpoints mirror student patterns: addCourse, getAllCourses, getCourseById, getCourseByCourseCode, updateCourse, deleteCourse.

Enrollment endpoints:
- POST /enrollments: enrollStudent
  - Creates EnrollmentRecord, auto-provisions AppUser credentials and returns EnrollmentWithCredentialsResponse.

- POST /enrollments/new-student: enrollNewStudent
  - Creates a Student (auto-generated roll number) and enrolls them in the course.

Developer tips:
- Always validate inputs at DTO level using jakarta.validation annotations (e.g., @NotBlank) to avoid nulls reaching the DB.
- When adding new endpoints, follow controller -> service -> repository pattern.

---

### AuthController (src/main/java/com/genc/lmsps/controller/AuthController.java)

Purpose: Manage user accounts and login flow.

Key endpoints:
- POST /api/auth/login
  - Accepts LoginRequest, returns AuthResponse (contains accessToken and expiry).
  - No @PreAuthorize: public endpoint.

- POST /api/auth/signup
  - Creates a student account by delegating to AuthService.createUser. Restricted to ADMIN/REGISTRAR.
  - Shows how to convert SignupRequest into ProvisionUserRequest for reuse.

- POST /api/auth/users and /api/auth/instructors
  - Admin endpoints to create arbitrary users and instructors with course assignments.

- GET /api/auth/me and /api/auth/my-courses
  - me() uses SecurityUtils.currentUsername() to fetch the logged-in username from the security context.
  - my-courses returns a list of course codes assigned to an instructor.

Security notes:
- Controller uses ApiResponse wrapper for consistent success/error formatting.
- @PreAuthorize annotations are checked by Spring Security at method-call time.

Developer tips:
- Login flow uses AuthenticationManager — errors during authentication are propagated and handled centrally by exception handlers.

---

### ScheduleController (src/main/java/com/genc/lmsps/controller/ScheduleController.java)

Purpose: Create and manage class timetable entries.

Important behavior:
- createClassSchedule checks for conflicts via ScheduleService; controller wraps exceptions into HTTP 400 responses with error messages.
- Query endpoints return lists or single schedule with 404 when not found.

Developer tips:
- Keep business rules (conflict detection) in service layer, not controller.

---

### ContentController (src/main/java/com/genc/lmsps/controller/ContentController.java)

Purpose: Upload/download course materials and manage assignment submissions.

Key features:
- Download endpoints decode Base64 fileData to bytes and set Content-Disposition headers for browser download.
- File data is marked write-only in entities for safety and to avoid large list payloads.
- Evaluate submission endpoint accepts marks and optional plagiarism score.

Pitfalls:
- Never return raw fileData in list responses — that causes huge JSON payloads.

---

### AttendanceController & AssessmentController

Both controllers follow similar patterns: simple CRUD endpoints calling their respective services. They return detailed reports (attendance percentage, at-risk lists, computed grades) from service helper methods.

---

## Services

General notes about services:
- Annotated with @Service and often @Transactional. Transactions ensure database consistency.
- Services should contain business logic; repositories only handle queries.
- Use helper private methods for repeated logic (example: populateStudentName in AttendanceService).

### EnrollmentService (src/main/java/com/genc/lmsps/service/EnrollmentService.java)

Responsibilities:
- Student CRUD, Course CRUD, Enrollment creation.
- Auto-provision AppUser for students when enrolling; sets ROLE_STUDENT and uses roll number as initial password.
- generateRollNumber: creates program-based prefix and zero-padded sequence.
- generateUsername: attempts to use student's full name or roll number and appends suffixes if needed to keep unique usernames.

Important lines:
- studentRepository.existsByRollNumber(request.rollNumber()) — guard against duplicates.
- enrollmentRecordRepository.save(new EnrollmentRecord(null, student.getStudentId(), course.getCourseCode())) — note that constructor often matches entity fields.
- appUserRepository.save(user) — writes AppUser; password is encoded with PasswordEncoder before saving.

Developer tips:
- Auto-generated credentials (username/password) should be communicated securely to students — current implementation returns password in API response for first-login convenience only.

---

### AuthService (src/main/java/com/genc/lmsps/service/AuthService.java)

Responsibilities:
- Authentication (login) via AuthenticationManager and JWT creation via JwtService.
- createUser/createInstructor methods to create accounts and map roles.
- getMyCourseCodes aggregates InstructorCourseAssignment rows into sorted unique codes.

Important lines:
- authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(...)) — this triggers DaoAuthenticationProvider configured in SecurityConfig.
- jwtService.issueToken(user) — returns token payload used to build AuthResponse.
- toAuthority(role) maps string like "STUDENT" to internal authority constant "ROLE_STUDENT".

Security notes:
- Passwords encoded with PasswordEncoder (BCrypt recommended).
- ensureCreationAllowed checks creator's authorities before allowing account creation.

---

### ScheduleService, ContentService, AssessmentService, AttendanceService

Summaries and key logic:
- ScheduleService.createSchedule: filters repository results to detect time conflicts — uses isTimeConflict helper that compares LocalTime ranges.
- ContentService.submitAssignment: simulates plagiarism score and sets submission status; evaluateSubmission allows override of plagiarism and decides RESUBMIT vs EVALUATED.
- AssessmentService.recordMarks: enriches result with student name, computes grade and GPA using computeGrade and computeGpa helpers.
- AttendanceService.getAttendancePercentage: uses repository counts to compute percentage and at-risk flag (<75%).

Developer tips:
- Put computation logic (grade/gpa) inside service, not controller, to keep controllers thin and testable.

---

## Entities (DB model explanations)

General notes:
- Entities are annotated with @Entity and @Table. Fields annotated with @Id, @GeneratedValue, @Column, and relations.
- Use @Enumerated(EnumType.STRING) for enums to store readable values (safer than ordinal).
- Use @Lob for large text (Base64 file data) and mark it write-only with Jackson annotations when needed.
- Use unique constraints to enforce business keys (courseCode, rollNumber, teacherId+courseCode).

### Student (src/main/java/com/genc/lmsps/entity/Student.java)

Fields:
- studentId: primary key (auto-generated).
- rollNumber: business key, unique and not null.
- fullName: required.
- program, semester: optional but useful for roll generation and reporting.
- enrollmentStatus: enum with ACTIVE, GRADUATED, DROPPED, ON_LEAVE.

Tip: rollNumber uniqueness enforced in DB and checked in service layer to provide friendly error messages.

---

### Course (src/main/java/com/genc/lmsps/entity/Course.java)

Fields:
- courseId: primary key.
- courseCode: unique business key (e.g. CS101).
- courseName: required.
- credits, maxCapacity, prerequisites, description: additional metadata.

---

### AppUser (src/main/java/com/genc/lmsps/entity/AppUser.java)

Purpose: Authentication account with roles and optional linkage to Student or Instructor.

Important fields:
- username (unique), password (encoded), displayName.
- studentId links to Student when account belongs to student.
- teacherId used for instructor accounts and used to lookup assigned courses.
- authorities: stored via @ElementCollection in app_user_authorities table; contains strings like ROLE_STUDENT.

Security caution:
- Never persist plain-text passwords. Use PasswordEncoder.
- When changing authority names, ensure SecurityConfig and JwtService mapping remain consistent.

---

### InstructorCourseAssignment, ClassSchedule, Exam, ExamResult, EnrollmentRecord, AttendanceRecord, AssignmentSubmission, CourseMaterial

Quick summaries:
- InstructorCourseAssignment: links teacherId to a course; unique constraint prevents duplicate assignment.
- ClassSchedule: stores scheduled class sessions (day, time, faculty, room) and is used by ScheduleService for conflict detection.
- Exam: scheduled exam details.
- ExamResult: stores marks, grade, gpa; grade/gpa computed in service.
- EnrollmentRecord: records student-course relation; unique constraint ensures once-per-course per student.
- AttendanceRecord: one row per class; attendanceStatus enum and helper methods enrich student name.
- AssignmentSubmission: supports file data in Base64 (write-only), submission status, plagiarismScore simulated.
- CourseMaterial: learning resource with optional fileData (Base64) and metadata. fileData is write-only and excluded from list endpoints.

---

## How to use these docs next

- Search for a feature (e.g., "enroll") and open the Controller -> Service -> Entity sections to trace end-to-end behavior.
- For hands-on learning: write a small integration test that calls the REST endpoint, then step through service methods.
- Ask for per-line annotated comments inside Java files if desired (the tool can insert Java comments near methods).

If you'd like, append in-file comments to specific Java files (e.g., annotate EnrollmentService methods with // comments). Reply with "annotate FILE" for a specific file or "annotate all" to add inline comments to all controllers/services/entities.
