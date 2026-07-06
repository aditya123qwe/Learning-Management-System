# LMSPS Project Flow and Beginner Guide

This document explains how the LMSPS monolith is organized and how a request travels through the application. It's written so a beginner can follow code, run the app, and extend it safely.

---

## Quick start (run locally)

1. Open a terminal in the project folder:

   Set-Location "C:\\Users\\2503585\\Desktop\\lmsps\\lmsps Backup\\lmsps\\lmsps-monolith-full"

2. Start with Maven wrapper:

   ..\mvnw.cmd -s "..\settings.xml" spring-boot:run

3. App runs at: http://localhost:8080

4. Default admin credentials (created on first run):

   username: admin123
   password: admin123

5. Useful endpoints:

   - Swagger UI: http://localhost:8080/swagger-ui.html
   - H2 Console: http://localhost:8080/h2-console (JDBC URL: jdbc:h2:file:./.data/lmsps-db)
   - Health: GET /api/auth/status

---

## High-level request flow (simple)

1. Client sends HTTP request to /api/**.
2. Spring Security (SecurityConfig) checks whether endpoint is public.
3. If protected, JWT from Authorization header is validated.
4. Controller method is invoked (the web layer).
5. Controller delegates to a Service (business logic layer).
6. Services use Repositories (data access) to read/write Entities (DB models).
7. Service returns DTOs to Controller.
8. Controller wraps DTO in ApiResponse/ResponseEntity and returns HTTP response.
9. GlobalExceptionHandler converts exceptions into consistent HTTP error responses.

Tip: Tracing a request uses these three folders: controller/ -> service/ -> repository/.

---

## Project structure (important paths)

src/main/java/com/genc/lmsps/
- LmspsApplication.java  ← application entrypoint
- config/                ← app configuration (Security, Bootstrapping)
- security/              ← JWT and user-details code
- controller/            ← REST endpoints (maps URLs to methods)
- service/               ← business logic, transactions
- repository/            ← Spring Data JPA interfaces (DB queries)
- entity/                ← JPA entities (DB tables)
- dto/                   ← request/response objects
- exception/             ← centralized error mapping

Static web UI: src/main/resources/static/
Configuration: src/main/resources/application.properties

---

## Module summaries (what each group does)

- Auth (/api/auth): login, JWT issuance, create users, profile.
- Enrollment (/api/enrollment): students, courses, enrollments, auto-provisioning accounts.
- Schedule (/api/schedule): class scheduling and conflict checks.
- Content (/api/content): upload/download course materials, assignment handling.
- Assessment (/api/assessment): exams, results computation and publishing.
- Attendance (/api/attendance): mark and report attendance; compute flags.

Cross-cutting:
- Security setup (SecurityConfig + JwtService)
- Bootstrap user creation (BootstrapUserConfig)
- Exception handling (GlobalExceptionHandler)

---

## Example flows (practical)

Login flow:
- POST /api/auth/login -> AuthController -> AuthService -> AuthenticationManager -> JwtService -> return token

Enroll new student:
- POST /api/enrollment/enrollments/new-student -> EnrollmentController -> EnrollmentService.registerStudent + enrollInCourse -> EnrollmentRecord persisted -> AppUser auto-created for student -> response contains username/password for first login

---

## How to read the code (for beginners)

1. Start with a request you care about (e.g., create course). Find the controller method in controller/.
2. Follow controller -> service call. Read service method JavaDoc and method body.
3. Note repository calls; inspect the repository interface to see query names.
4. Inspect entity class to understand what fields exist and database relationships.
5. If passwords or auth involved, inspect security/JwtService and SecurityConfig for how tokens and roles are handled.

Common patterns:
- @RestController and @RequestMapping annotate controllers.
- DTO classes in dto/ are thin and used to avoid sending entities directly over the network.
- Services often annotated with @Service and @Transactional for DB operations.
- Repositories extend JpaRepository<T, ID> and define findByX methods.

---

## Where to extend or add a feature

1. Add API route: create a Controller method (controller/).
2. Add business logic: implement Service method and call repositories.
3. Add DB schema: create Entity and Repository, then use in Service.
4. Add DTOs for request/response.
5. Add unit tests under src/test/java matching the feature.

---

## Glossary (quick definitions)

- DTO: Data Transfer Object — small class to carry request/response data.
- Entity: JPA-mapped class representing a DB table.
- Repository: Interface for DB access methods (Spring Data JPA).
- Service: Business logic layer.
- Controller: HTTP endpoint layer.
- JWT: JSON Web Token used for stateless authentication.

---

## Notes

- The project is intentionally structured as a monolith to simplify learning. Patterns here translate easily when splitting into microservices.
- For security-sensitive changes, update both SecurityConfig and JwtService together.

If you prefer, the LINE_BY_LINE_CODE_EXPLANATION.md file contains step-by-step line explanations for the core classes. That file can be extended automatically; request which packages to expand next.
