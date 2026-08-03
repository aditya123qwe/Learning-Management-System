package com.genc.lmsps.controller;

import com.genc.lmsps.entity.Exam;
import com.genc.lmsps.entity.ExamResult;
import com.genc.lmsps.service.AssessmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AssessmentController — exams, results, grades, GPA.
 * Base URL: /api/assessment
 */
@RestController
@RequestMapping("/api/assessment")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AssessmentController {

    private final AssessmentService assessmentService;

    // === EXAMS ===

    @PostMapping("/exams")
    public ResponseEntity<?> scheduleExam(@RequestBody Exam exam) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assessmentService.scheduleExam(exam));
    }

    @GetMapping("/exams")
    public ResponseEntity<List<Exam>> getAllExams() {
        return ResponseEntity.ok(assessmentService.getAllExams());
    }

    @GetMapping("/exams/{id}")
    public ResponseEntity<?> getExamById(@PathVariable Long id) {
        return assessmentService.getExamById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/exams/course/{courseCode}")
    public ResponseEntity<List<Exam>> getExamsByCourse(@PathVariable String courseCode) {
        return ResponseEntity.ok(assessmentService.getExamsByCourse(courseCode));
    }

    @DeleteMapping("/exams/{id}")
    public ResponseEntity<?> deleteExam(@PathVariable Long id) {
        assessmentService.deleteExam(id);
        return ResponseEntity.ok(Map.of("message", "Exam deleted successfully"));
    }

    // === RESULTS ===

    @PostMapping("/results")
    public ResponseEntity<?> recordMarks(@RequestBody ExamResult result) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(assessmentService.recordMarks(result));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/results")
    public ResponseEntity<List<ExamResult>> getAllResults() {
        return ResponseEntity.ok(assessmentService.getAllResults());
    }

    @GetMapping("/results/{id}")
    public ResponseEntity<?> getResultById(@PathVariable Long id) {
        return assessmentService.getResultById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/results/student/{studentId}")
    public ResponseEntity<List<ExamResult>> getResultsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(assessmentService.getResultsByStudent(studentId));
    }

    @GetMapping("/results/course/{courseCode}")
    public ResponseEntity<List<ExamResult>> getResultsByCourse(@PathVariable String courseCode) {
        return ResponseEntity.ok(assessmentService.getResultsByCourse(courseCode));
    }

    @PutMapping("/results/{id}/publish")
    public ResponseEntity<?> publishResult(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(assessmentService.publishResult(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/results/{id}")
    public ResponseEntity<?> deleteResult(@PathVariable Long id) {
        assessmentService.deleteResult(id);
        return ResponseEntity.ok(Map.of("message", "Result deleted successfully"));
    }

    @GetMapping("/grade")
    public ResponseEntity<?> computeGrade(@RequestParam Double marks, @RequestParam Double maxMarks) {
        String grade = assessmentService.computeGrade(marks, maxMarks);
        double gpa   = assessmentService.computeGpa(marks, maxMarks);
        return ResponseEntity.ok(Map.of(
                "grade", grade, "gpa", gpa, "percentage", (marks / maxMarks) * 100));
    }
}

