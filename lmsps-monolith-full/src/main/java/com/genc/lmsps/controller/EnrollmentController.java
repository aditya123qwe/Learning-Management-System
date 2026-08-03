package com.genc.lmsps.controller;

import com.genc.lmsps.dto.*;
import com.genc.lmsps.entity.Student;
import com.genc.lmsps.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * EnrollmentController — students, courses, and enrollment records.
 *
 * Base URL: /api/enrollment
 *
 * Students:  GET/POST/PUT/DELETE /students
 * Courses:   GET/POST/PUT/DELETE /courses
 * Enroll:    POST /enrollments or /enrollments/new-student
 */
@RestController
@RequestMapping("/api/enrollment")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    // --- Students ---

    @PostMapping("/students")
    @PreAuthorize("hasAnyRole('ADMIN','REGISTRAR')")
    public ResponseEntity<ApiResponse<StudentResponse>> registerStudent(@Valid @RequestBody StudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Student registered", enrollmentService.registerStudent(request)));
    }

    @GetMapping("/students")
    @PreAuthorize("hasAnyRole('ADMIN','REGISTRAR','INSTRUCTOR','FACULTY')")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> getAllStudents() {
        return ResponseEntity.ok(ApiResponse.success("Students fetched", enrollmentService.getAllStudents()));
    }

    @GetMapping("/students/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','REGISTRAR','INSTRUCTOR','FACULTY','STUDENT')")
    public ResponseEntity<ApiResponse<StudentResponse>> getStudentById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Student fetched", enrollmentService.getStudentById(id)));
    }

    @GetMapping("/students/roll/{rollNumber}")
    @PreAuthorize("hasAnyRole('ADMIN','REGISTRAR','INSTRUCTOR','FACULTY')")
    public ResponseEntity<ApiResponse<StudentResponse>> getStudentByRoll(@PathVariable String rollNumber) {
        return ResponseEntity.ok(ApiResponse.success("Student fetched", enrollmentService.getStudentByRollNumber(rollNumber)));
    }

    @PutMapping("/students/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','REGISTRAR')")
    public ResponseEntity<ApiResponse<StudentResponse>> updateStudent(@PathVariable Long id,
            @Valid @RequestBody StudentRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Student updated", enrollmentService.updateStudent(id, request)));
    }

    @DeleteMapping("/students/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable Long id) {
        enrollmentService.deleteStudent(id);
        return ResponseEntity.ok(ApiResponse.success("Student deleted", null));
    }

    @GetMapping("/students/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN','REGISTRAR')")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> getStudentsByStatus(
            @PathVariable Student.EnrollmentStatus status) {
        return ResponseEntity.ok(ApiResponse.success("Students fetched", enrollmentService.getStudentsByStatus(status)));
    }

    @GetMapping("/students/course/{courseCode}")
    @PreAuthorize("hasAnyRole('ADMIN','REGISTRAR','INSTRUCTOR','FACULTY')")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> getStudentsForCourse(@PathVariable String courseCode) {
        return ResponseEntity.ok(ApiResponse.success("Students fetched", enrollmentService.getStudentsForCourse(courseCode)));
    }

    // --- Courses ---

    @PostMapping("/courses")
    @PreAuthorize("hasAnyRole('ADMIN','REGISTRAR')")
    public ResponseEntity<ApiResponse<CourseResponse>> addCourse(@Valid @RequestBody CourseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Course created", enrollmentService.addCourse(request)));
    }

    @GetMapping("/courses")
    @PreAuthorize("hasAnyRole('ADMIN','REGISTRAR','INSTRUCTOR','FACULTY','STUDENT')")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getAllCourses() {
        return ResponseEntity.ok(ApiResponse.success("Courses fetched", enrollmentService.getAllCourses()));
    }

    @GetMapping("/courses/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','REGISTRAR','INSTRUCTOR','FACULTY','STUDENT')")
    public ResponseEntity<ApiResponse<CourseResponse>> getCourseById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Course fetched", enrollmentService.getCourseById(id)));
    }

    @GetMapping("/courses/code/{courseCode}")
    @PreAuthorize("hasAnyRole('ADMIN','REGISTRAR','INSTRUCTOR','FACULTY','STUDENT')")
    public ResponseEntity<ApiResponse<CourseResponse>> getCourseByCourseCode(@PathVariable String courseCode) {
        return ResponseEntity.ok(ApiResponse.success("Course fetched", enrollmentService.getCourseByCourseCode(courseCode)));
    }

    @PutMapping("/courses/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','REGISTRAR')")
    public ResponseEntity<ApiResponse<CourseResponse>> updateCourse(@PathVariable Long id,
            @Valid @RequestBody CourseRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Course updated", enrollmentService.updateCourse(id, request)));
    }

    @DeleteMapping("/courses/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable Long id) {
        enrollmentService.deleteCourse(id);
        return ResponseEntity.ok(ApiResponse.success("Course deleted", null));
    }

    // --- Enrollments ---

    @PostMapping("/enrollments")
    @PreAuthorize("hasAnyRole('ADMIN','REGISTRAR')")
    public ResponseEntity<ApiResponse<EnrollmentWithCredentialsResponse>> enrollStudent(
            @Valid @RequestBody EnrollmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Enrollment created", enrollmentService.enrollInCourse(request)));
    }

    @PostMapping("/enrollments/new-student")
    @PreAuthorize("hasAnyRole('ADMIN','REGISTRAR')")
    public ResponseEntity<ApiResponse<EnrollmentWithCredentialsResponse>> enrollNewStudent(
            @Valid @RequestBody NewStudentEnrollmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Student enrolled", enrollmentService.enrollNewStudent(request)));
    }

    @GetMapping("/students/{studentId}/profile")
    @PreAuthorize("hasAnyRole('ADMIN','REGISTRAR','INSTRUCTOR','FACULTY','STUDENT')")
    public ResponseEntity<ApiResponse<StudentCourseViewResponse>> getStudentProfile(@PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.success("Profile fetched",
                enrollmentService.getStudentProfileWithCourses(studentId)));
    }

    @GetMapping("/students/{studentId}/courses")
    @PreAuthorize("hasAnyRole('ADMIN','REGISTRAR','INSTRUCTOR','FACULTY','STUDENT')")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getCoursesForStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.success("Courses fetched",
                enrollmentService.getCoursesForStudent(studentId)));
    }
}

