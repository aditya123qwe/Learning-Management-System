package com.genc.lmsps.service;

import com.genc.lmsps.entity.Exam;
import com.genc.lmsps.entity.ExamResult;
import com.genc.lmsps.entity.Student;
import com.genc.lmsps.repository.ExamRepository;
import com.genc.lmsps.repository.ExamResultRepository;
import com.genc.lmsps.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * AssessmentService manages exams and exam results.
 *
 * MONOLITH DIFFERENCE:
 * Student name lookup is a direct Java call to StudentRepository —
 * no Feign HTTP client needed (that was required in the microservices version).
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AssessmentService {

    private final ExamRepository       examRepository;
    private final ExamResultRepository resultRepository;
    private final StudentRepository    studentRepository; // direct call — no HTTP!

    // --- Exams ---

    public Exam scheduleExam(Exam exam)                            { return examRepository.save(exam); }
    public List<Exam> getAllExams()                                 { return examRepository.findAll(); }
    public Optional<Exam> getExamById(Long id)                     { return examRepository.findById(id); }
    public List<Exam> getExamsByCourse(String courseCode)          { return examRepository.findByCourseCode(courseCode); }
    public void deleteExam(Long id)                                { examRepository.deleteById(id); }

    // --- Results ---

    public ExamResult recordMarks(ExamResult result) {
        // Populate student name from StudentRepository directly (no HTTP)
        enrichStudentName(result);
        result.setGrade(computeGrade(result.getMarksObtained(), result.getMaxMarks()));
        result.setGpa(computeGpa(result.getMarksObtained(), result.getMaxMarks()));
        return resultRepository.save(result);
    }

    public ExamResult publishResult(Long id) {
        return resultRepository.findById(id).map(r -> {
            r.setResultStatus(ExamResult.ResultStatus.PUBLISHED);
            return resultRepository.save(r);
        }).orElseThrow(() -> new RuntimeException("Result not found: " + id));
    }

    public List<ExamResult> getAllResults()                                { return enrichAll(resultRepository.findAll()); }
    public Optional<ExamResult> getResultById(Long id)                    { return resultRepository.findById(id).map(this::enrich); }
    public List<ExamResult> getResultsByStudent(Long studentId)           { return enrichAll(resultRepository.findByStudentId(studentId)); }
    public List<ExamResult> getResultsByCourse(String courseCode)         { return enrichAll(resultRepository.findByCourseCode(courseCode)); }
    public void deleteResult(Long id)                                      { resultRepository.deleteById(id); }

    // --- Grade / GPA computation ---

    public String computeGrade(Double marks, Double maxMarks) {
        if (marks == null || maxMarks == null || maxMarks == 0) return "N/A";
        double pct = (marks / maxMarks) * 100;
        if (pct >= 90) return "A+";
        if (pct >= 80) return "A";
        if (pct >= 70) return "B+";
        if (pct >= 60) return "B";
        if (pct >= 50) return "C";
        if (pct >= 40) return "D";
        return "F";
    }

    public double computeGpa(Double marks, Double maxMarks) {
        if (marks == null || maxMarks == null || maxMarks == 0) return 0.0;
        double pct = (marks / maxMarks) * 100;
        if (pct >= 90) return 4.0;
        if (pct >= 80) return 3.7;
        if (pct >= 70) return 3.3;
        if (pct >= 60) return 3.0;
        if (pct >= 50) return 2.0;
        if (pct >= 40) return 1.0;
        return 0.0;
    }

    // --- helpers ---

    private void enrichStudentName(ExamResult result) {
        if (result == null || result.getStudentId() == null) return;
        if (result.getStudentName() != null && !result.getStudentName().isBlank()) return;
        studentRepository.findById(result.getStudentId())
                .map(Student::getFullName)
                .ifPresent(result::setStudentName);
    }

    private ExamResult enrich(ExamResult r) { enrichStudentName(r); return r; }

    private List<ExamResult> enrichAll(List<ExamResult> list) {
        list.forEach(this::enrichStudentName);
        return list;
    }
}

