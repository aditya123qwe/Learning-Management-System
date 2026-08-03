package com.genc.lmsps.service;

import com.genc.lmsps.dto.*;
import com.genc.lmsps.entity.*;
import com.genc.lmsps.exception.BadRequestException;
import com.genc.lmsps.exception.ResourceNotFoundException;
import com.genc.lmsps.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * EnrollmentService manages students, courses and enrollment records.
 *
 * MONOLITH DIFFERENCE:
 * When enrolling a student, it creates the AppUser login account directly
 * (no HTTP call to auth-service — it's all in the same JVM).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class EnrollmentService {

    private final StudentRepository       studentRepository;
    private final CourseRepository        courseRepository;
    private final EnrollmentRecordRepository enrollmentRecordRepository;
    private final AppUserRepository       appUserRepository;
    private final PasswordEncoder         passwordEncoder;

    // === STUDENT CRUD ===

    public StudentResponse registerStudent(StudentRequest request) {
        if (studentRepository.existsByRollNumber(request.rollNumber())) {
            throw new BadRequestException("Roll number already exists: " + request.rollNumber());
        }
        Student student = new Student();
        student.setRollNumber(request.rollNumber());
        student.setFullName(request.fullName());
        student.setProgram(request.program());
        student.setSemester(request.semester());
        student.setEnrollmentStatus(
                request.enrollmentStatus() == null ? Student.EnrollmentStatus.ACTIVE : request.enrollmentStatus());
        return toStudentResponse(studentRepository.save(student));
    }

    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll().stream().map(this::toStudentResponse).toList();
    }

    public StudentResponse getStudentById(Long id) {
        return toStudentResponse(fetchStudent(id));
    }

    public StudentResponse getStudentByRollNumber(String rollNumber) {
        return toStudentResponse(studentRepository.findByRollNumber(rollNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + rollNumber)));
    }

    public StudentResponse updateStudent(Long id, StudentRequest request) {
        Student s = fetchStudent(id);
        s.setFullName(request.fullName());
        s.setProgram(request.program());
        s.setSemester(request.semester());
        if (request.enrollmentStatus() != null) s.setEnrollmentStatus(request.enrollmentStatus());
        return toStudentResponse(studentRepository.save(s));
    }

    public void deleteStudent(Long id) {
        Student student = fetchStudent(id);
        // Remove dependent records first to avoid stale references to a deleted student.
        enrollmentRecordRepository.deleteByStudentId(student.getStudentId());
        appUserRepository.deleteByStudentId(student.getStudentId());
        studentRepository.delete(student);
    }

    public List<StudentResponse> getStudentsByStatus(Student.EnrollmentStatus status) {
        return studentRepository.findByEnrollmentStatus(status).stream().map(this::toStudentResponse).toList();
    }

    public List<StudentResponse> getStudentsForCourse(String courseCode) {
        Course course = fetchCourseByCode(courseCode);
        return enrollmentRecordRepository.findByCourseCodeIgnoreCase(course.getCourseCode()).stream()
                .map(EnrollmentRecord::getStudentId).distinct()
                .map(this::fetchStudent).map(this::toStudentResponse).toList();
    }

    // === COURSE CRUD ===

    public CourseResponse addCourse(CourseRequest request) {
        if (courseRepository.existsByCourseCode(request.courseCode())) {
            throw new BadRequestException("Course code already exists: " + request.courseCode());
        }
        Course c = new Course();
        c.setCourseCode(request.courseCode());
        c.setCourseName(request.courseName());
        c.setCredits(request.credits());
        c.setMaxCapacity(request.maxCapacity());
        c.setPrerequisites(request.prerequisites());
        c.setDescription(request.description());
        return toCourseResponse(courseRepository.save(c));
    }

    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAll().stream().map(this::toCourseResponse).toList();
    }

    public CourseResponse getCourseById(Long id) {
        return toCourseResponse(fetchCourse(id));
    }

    public CourseResponse getCourseByCourseCode(String courseCode) {
        return toCourseResponse(fetchCourseByCode(courseCode));
    }

    public CourseResponse updateCourse(Long id, CourseRequest request) {
        Course c = fetchCourse(id);
        c.setCourseName(request.courseName());
        c.setCredits(request.credits());
        c.setMaxCapacity(request.maxCapacity());
        c.setPrerequisites(request.prerequisites());
        c.setDescription(request.description());
        return toCourseResponse(courseRepository.save(c));
    }

    public void deleteCourse(Long id) {
        courseRepository.delete(fetchCourse(id));
    }

    // === ENROLLMENT ===

    public EnrollmentWithCredentialsResponse enrollInCourse(EnrollmentRequest request) {
        Student student = fetchStudent(request.studentId());
        Course  course  = fetchCourseByCode(request.courseCode());

        if (enrollmentRecordRepository.existsByStudentIdAndCourseCode(
                student.getStudentId(), course.getCourseCode())) {
            throw new BadRequestException("Already enrolled in course: " + course.getCourseCode());
        }

        EnrollmentRecord saved = enrollmentRecordRepository.save(
                new EnrollmentRecord(null, student.getStudentId(), course.getCourseCode()));

        // Auto-provision login for the student (same DB — direct call)
        String password = student.getRollNumber();
        AppUser user    = appUserRepository.findByStudentId(student.getStudentId()).orElse(null);
        boolean created = false;
        String username;

        if (user == null) {
            username = generateUsername(student);
            user = AppUser.builder()
                    .username(username)
                    .password(passwordEncoder.encode(password))
                    .displayName(student.getFullName())
                    .studentId(student.getStudentId())
                    .authorities(new LinkedHashSet<>(Set.of("ROLE_STUDENT")))
                    .enabled(true)
                    .build();
            created = true;
        } else {
            username = user.getUsername();
            user.setPassword(passwordEncoder.encode(password));
            user.setDisplayName(student.getFullName());
            user.getAuthorities().add("ROLE_STUDENT");
        }
        appUserRepository.save(user);

        return new EnrollmentWithCredentialsResponse(
                saved.getEnrollmentId(), saved.getStudentId(),
                student.getRollNumber(), student.getFullName(),
                saved.getCourseCode(), username, password, created);
    }

    public EnrollmentWithCredentialsResponse enrollNewStudent(NewStudentEnrollmentRequest request) {
        fetchCourseByCode(request.courseCode()); // validate course exists first
        Student s = new Student();
        s.setRollNumber(generateRollNumber(request.program()));
        s.setFullName(request.fullName());
        s.setProgram(request.program());
        s.setSemester(request.semester());
        s.setEnrollmentStatus(Student.EnrollmentStatus.ACTIVE);
        s = studentRepository.save(s);
        return enrollInCourse(new EnrollmentRequest(s.getStudentId(), request.courseCode()));
    }

    public StudentCourseViewResponse getStudentProfileWithCourses(Long studentId) {
        StudentResponse student = getStudentById(studentId);
        List<CourseResponse> courses = enrollmentRecordRepository.findByStudentId(studentId).stream()
                .map(EnrollmentRecord::getCourseCode)
                .map(this::fetchCourseByCode)
                .map(this::toCourseResponse)
                .toList();
        return new StudentCourseViewResponse(student, courses);
    }

    public List<CourseResponse> getCoursesForStudent(Long studentId) {
        fetchStudent(studentId);
        return enrollmentRecordRepository.findByStudentId(studentId).stream()
                .map(EnrollmentRecord::getCourseCode)
                .map(this::fetchCourseByCode)
                .map(this::toCourseResponse)
                .toList();
    }

    // --- helpers ---

    private Student fetchStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
    }

    private Course fetchCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + id));
    }

    private Course fetchCourseByCode(String code) {
        return courseRepository.findByCourseCodeIgnoreCase(code)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + code));
    }

    private String generateRollNumber(String program) {
        String base = abbreviateProgram(program);
        int seq = studentRepository.findByProgram(program).size() + 1;
        String roll;
        do { roll = base + String.format("%04d", seq++); }
        while (studentRepository.existsByRollNumber(roll));
        return roll;
    }

    private String abbreviateProgram(String program) {
        if (program == null || program.isBlank()) return "STU";
        StringBuilder sb = new StringBuilder();
        for (String word : program.trim().split("\\s+")) {
            if (!word.isEmpty()) sb.append(Character.toUpperCase(word.charAt(0)));
        }
        return sb.isEmpty() ? "STU" : sb.toString();
    }

    private String generateUsername(Student s) {
        String base = (s.getFullName() == null || s.getFullName().isBlank())
                ? s.getRollNumber() : s.getFullName().trim();
        if (!appUserRepository.existsByUsername(base)) return base;
        String candidate = base + " " + s.getRollNumber();
        int n = 1;
        while (appUserRepository.existsByUsername(candidate))
            candidate = base + " " + s.getRollNumber() + "-" + n++;
        return candidate;
    }

    private StudentResponse toStudentResponse(Student s) {
        return new StudentResponse(s.getStudentId(), s.getRollNumber(), s.getFullName(),
                s.getProgram(), s.getSemester(), s.getEnrollmentStatus());
    }

    private CourseResponse toCourseResponse(Course c) {
        return new CourseResponse(c.getCourseId(), c.getCourseCode(), c.getCourseName(),
                c.getCredits(), c.getMaxCapacity(), c.getPrerequisites(), c.getDescription());
    }
}

