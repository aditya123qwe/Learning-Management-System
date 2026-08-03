# LMSPS Monolith Full — Beginner Friendly

A **single Spring Boot application** with all the same functionality as the original 9-service microservices project.

## Why this is easier to understand

| Feature | Microservices | This Monolith |
|---|---|---|
| Servers to start | 9 (Eureka, Config, Gateway + 6 services) | **1** |
| Port to remember | 8 (8761, 8888, 8092…) | **8080** |
| Configuration files | 21 properties files | **1 file** |
| Database | MySQL (must install) | **H2 (built-in)** |
| Service calls | HTTP over Feign clients | **Direct Java method calls** |

## Project structure

```
src/main/java/com/genc/lmsps/
    LmspsApplication.java       ← main entry point
    config/
        SecurityConfig.java     ← JWT setup, roles, CORS
        BootstrapUserConfig.java← seeds default admin user
    security/
        JwtService.java         ← signs JWT tokens
        DatabaseUserDetailsService.java ← loads users for login
        SecurityUtils.java      ← "who is logged in?"
    entity/           ← database tables (11 entities)
    repository/       ← database queries (11 repositories)
    dto/              ← request/response objects
    service/          ← business logic (6 services)
    controller/       ← REST API endpoints (6 controllers)
    exception/        ← error handling
```

## Run (only one command)

```powershell
Set-Location "C:\Users\2503585\Desktop\lmsps\lmsps Backup\lmsps\lmsps-monolith-full"
..\mvnw.cmd -s "..\settings.xml" spring-boot:run
```

App starts on **http://localhost:8080**

## Default admin user

```
username: admin123
password: admin123
```

Created automatically on first startup. Use it to login and manage users.

## API Modules (all on port 8080)

| Module | Base URL |
|---|---|
| Auth | `/api/auth` |
| Enrollment | `/api/enrollment` |
| Schedule | `/api/schedule` |
| Content | `/api/content` |
| Assessment | `/api/assessment` |
| Attendance | `/api/attendance` |

## Quick API walkthrough

### 1) Login — get a JWT token

```powershell
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/auth/login" `
  -ContentType "application/json" `
  -Body '{"username":"admin123","password":"admin123"}'
```

Copy the `accessToken` from the response.

### 2) Create a course (use token from step 1)

```powershell
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/enrollment/courses" `
  -ContentType "application/json" `
  -Headers @{Authorization="Bearer YOUR_TOKEN_HERE"} `
  -Body '{"courseCode":"CS101","courseName":"Intro to CS","credits":3,"maxCapacity":30}'
```

### 3) Enroll a new student (register + enroll in one step)

```powershell
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/enrollment/enrollments/new-student" `
  -ContentType "application/json" `
  -Headers @{Authorization="Bearer YOUR_TOKEN_HERE"} `
  -Body '{"fullName":"Alice Smith","program":"Computer Science","semester":1,"courseCode":"CS101"}'
```

## Useful URLs

| URL | Description |
|---|---|
| http://localhost:8080/swagger-ui.html | Browse all APIs visually |
| http://localhost:8080/h2-console | View DB tables (JDBC URL: `jdbc:h2:file:./.data/lmsps-db`) |
| http://localhost:8080/api/auth/status | Health check (no token needed) |

## Test

```powershell
Set-Location "C:\Users\2503585\Desktop\lmsps\lmsps Backup\lmsps\lmsps-monolith-full"
..\mvnw.cmd -s "..\settings.xml" test
```

Both tests pass (`AuthControllerTest` + `EnrollmentFlowTest`).

## Switch to MySQL (when ready)

1. Comment out the H2 datasource lines in `application.properties`
2. Uncomment the MySQL lines at the bottom
3. Set your MySQL password
4. Restart

