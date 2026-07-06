# LMSPS Line-by-Line Code Explanation (Core Files)

This file shows clear, beginner-friendly, line-focused explanations for the core classes that drive application flow. For each class below, key blocks and lines are explained so readers can understand what each piece does and why it's needed.

---

## 1) src/main/java/com/genc/lmsps/LmspsApplication.java

Explanation (line-focused):

- package declaration: groups the class in the project's Java package hierarchy.
- imports: bring Spring Boot classes used to start the app.
- @SpringBootApplication: a convenience annotation that enables component scanning, auto-configuration, and config properties — this tells Spring to find controllers, services, and components automatically.
- public class LmspsApplication: application entry class.
- public static void main(String[] args): JVM entry point. Inside, SpringApplication.run(LmspsApplication.class, args) creates the Spring context and starts the embedded web server (Tomcat), loading all beans.

Why it matters: This is the file you run to start the app.

---

## 2) src/main/java/com/genc/lmsps/config/SecurityConfig.java

Key concepts explained:

- Disabling CSRF: In stateless JWT APIs, CSRF protection (which relies on session cookies) is disabled because API clients send tokens explicitly.
- CORS policy: Permits browser apps from other origins to call the backend; the project sets a permissive policy for learning but tighten it in production.
- HttpSecurity.authorizeHttpRequests: defines which endpoints are public (login, swagger, H2 console) and secures everything else under /api/**.
- Jwt decoder/encoder: reads HMAC secret from properties and provides beans to sign/verify JWTs.
- DaoAuthenticationProvider + BCryptPasswordEncoder: used when logging in with username/password (Password stored hashed with BCrypt).

Common pitfall: When changing roles or JWT claims, update both the encoder/decoder mapping and SecurityUtils that parse authorities.

---

## 3) src/main/java/com/genc/lmsps/controller/AuthController.java

Pattern (common to controllers):

- @RestController + @RequestMapping("/api/auth"): makes methods inside respond to HTTP calls under this path and return JSON.
- Methods annotated with @PostMapping or @GetMapping: map specific HTTP verbs and sub-paths.
- @Valid on request body parameters: triggers Spring validation and returns 400 if invalid.
- Use of ResponseEntity<ApiResponse<T>>: wrapper that standardizes success/error payloads and allows custom HTTP status codes.

Typical method flow (login):
1. Spring deserializes JSON to LoginRequest DTO.
2. Controller calls AuthService.login(loginRequest).
3. AuthService authenticates user and returns AuthResponse containing accessToken.
4. Controller wraps that into ApiResponse and returns 200 OK.

---

## 4) src/main/java/com/genc/lmsps/service/EnrollmentService.java

Important blocks explained:

- @Service and @Transactional: marks the class as a service bean and ensures DB operations within methods are wrapped in transactions (commit on success, rollback on exception).
- registerStudent(StudentRequest): checks for duplicate roll numbers (business key), maps StudentRequest to Student entity, saves via StudentRepository, returns StudentResponse DTO.
- addCourse(CourseRequest): checks for duplicate course code, saves Course entity.
- enrollInCourse(studentId, courseId): typical steps:
  - fetch and validate student and course (throw ResourceNotFoundException if missing)
  - check for existing enrollment -> prevents duplicates
  - create EnrollmentRecord entity and save
  - auto-provision AppUser for the student if no user exists: generate username, set password (BCrypt encoded), assign ROLE_STUDENT
  - return enrollment result including generated credentials (first-login password)

Why auto-provisioning exists: simplifies onboarding in learning/demo environments; in production, separate identity management is preferred.

---

## 5) src/main/java/com/genc/lmsps/service/AuthService.java

Key responsibilities:

- login(LoginRequest): uses AuthenticationManager to authenticate UsernamePasswordAuthenticationToken. If authentication succeeds, JwtService.issueToken builds a JWT containing username and authorities.
- createUser(SignupRequest): validates uniqueness, maps request to AppUser entity, encodes password with BCrypt, assigns role authorities, saves to AppUserRepository.
- createInstructor: similar to createUser but also links instructor to courses.

Security note: Passwords are never stored in plain text. Always use BCryptPasswordEncoder when creating/updating passwords.

---

## 6) src/main/java/com/genc/lmsps/exception/GlobalExceptionHandler.java

What it provides:

- @ControllerAdvice: intercepts exceptions thrown by controllers and services.
- @ExceptionHandler methods: map specific exceptions to HTTP status codes and structured error bodies (ApiResponse with error details).
- Validation error mapping: extracts human-friendly field errors and returns 400 with the first validation message.

Why this is helpful: Keeps controllers thin and ensures that clients see consistent error formats.

---

## How to expand these explanations for other files

If more classes need line-by-line details, follow this pattern:
1. Open the target class and copy its imports, annotations, fields, and methods.
2. For each method, explain:
   - purpose (one line)
   - inputs/outputs (DTOs/entities)
   - side effects (DB writes, external calls)
   - important conditions (validation, exceptions thrown)
3. Explain any non-obvious helper methods and query methods used from repositories.

---

If you'd like, next steps can be:
- Expand this file to include every controller and service automatically.
- Add per-entity field explanations to help understand DB schema.

Tell me which packages to expand next (controller/service/entity/repository) and the work will continue.
