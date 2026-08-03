package com.genc.lmsps;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * LMSPS Monolith — single Spring Boot application.
 *
 * This application combines all modules from the microservices project:
 *   - Auth       (login, JWT, user management)
 *   - Enrollment (students, courses, enrollment records)
 *   - Schedule   (class timetable)
 *   - Content    (course materials, assignment submissions)
 *   - Assessment (exams, results, grades, GPA)
 *   - Attendance (attendance records, at-risk analysis)
 *
 * All run in one process on port 8080.
 *
 * HOW IT DIFFERS FROM MICROSERVICES:
 *   - No API Gateway — call http://localhost:8080 directly.
 *   - No Eureka     — no service registry needed.
 *   - No Config Server — all config is in application.properties.
 *   - Services talk to each other via direct Java method calls.
 */
@SpringBootApplication
public class LmspsApplication {

    public static void main(String[] args) {
        SpringApplication.run(LmspsApplication.class, args);
    }
}

