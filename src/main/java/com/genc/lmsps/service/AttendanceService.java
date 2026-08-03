package com.genc.lmsps.service;

import com.genc.lmsps.entity.AttendanceRecord;
import com.genc.lmsps.entity.ExamResult;
import com.genc.lmsps.entity.Student;
import com.genc.lmsps.repository.AttendanceRepository;
import com.genc.lmsps.repository.ExamResultRepository;
import com.genc.lmsps.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository    studentRepository;
    private final ExamResultRepository examResultRepository;// direct call — no HTTP!

    public AttendanceRecord markAttendance(AttendanceRecord record) {
        populateStudentName(record);
        return attendanceRepository.save(record);
    }

    public List<AttendanceRecord> getAllRecords()                           { return enrich(attendanceRepository.findAll()); }
    public Optional<AttendanceRecord> getRecordById(Long id)               { return attendanceRepository.findById(id).map(this::enrich1); }
    public List<AttendanceRecord> getRecordsByStudent(Long studentId)      { return enrich(attendanceRepository.findByStudentId(studentId)); }
    public List<AttendanceRecord> getRecordsByCourse(String courseCode)    { return enrich(attendanceRepository.findByCourseCode(courseCode)); }

    /** Returns attendance % for a student in a course. */
    public Map<String, Object> getAttendancePercentage(Long studentId, String courseCode) {
        long present = attendanceRepository.countPresentByStudentAndCourse(studentId, courseCode);
        long total   = attendanceRepository.countTotalByStudentAndCourse(studentId, courseCode);
        double pct   = total > 0 ? (double) present / total * 100 : 0.0;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("studentId", studentId);
        result.put("courseCode", courseCode);
        result.put("totalClasses", total);
        result.put("presentCount", present);
        result.put("absentCount", total - present);
        result.put("attendancePercentage", Math.round(pct * 100.0) / 100.0);
        result.put("atRisk", pct < 75.0);
        return result;
    }

    /** Returns all students whose attendance is below 75% in a course. */
    public List<Map<String, Object>> flagAtRiskStudents(String courseCode) {
        Set<Long> studentIds = new HashSet<>();
        attendanceRepository.findByCourseCode(courseCode).forEach(r -> studentIds.add(r.getStudentId()));
        return studentIds.stream()
                .map(id -> getAttendancePercentage(id, courseCode))
                .filter(stats -> (boolean) stats.get("atRisk"))
                .toList();
    }

    /** Returns attendance summary across all courses for a student. */
    public Map<String, Object> generatePerformanceReport(Long studentId) {

        List<AttendanceRecord> records =
                enrich(attendanceRepository.findByStudentId(studentId));

        Map<String, List<AttendanceRecord>> byCourse = new LinkedHashMap<>();

        records.forEach(r ->
                byCourse.computeIfAbsent(
                        r.getCourseCode(),
                        k -> new ArrayList<>()
                ).add(r));

        List<Map<String, Object>> courseStats = byCourse.keySet().stream()
                .map(code -> getAttendancePercentage(studentId, code))
                .toList();

        // Calculate Average CGPA
        List<ExamResult> results =
                examResultRepository.findByStudentId(studentId);

        double avgCgpa = results.stream()
                .filter(r -> r.getGpa() != null)
                .mapToDouble(ExamResult::getGpa)
                .average()
                .orElse(0.0);

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("studentId", studentId);
        report.put("totalCoursesTracked", courseStats.size());
        report.put("averageCgpa", Math.round(avgCgpa * 100.0) / 100.0);
        report.put("courseWiseAttendance", courseStats);

        return report;
    }

    public AttendanceRecord updateRecord(Long id, AttendanceRecord updated) {
        return attendanceRepository.findById(id).map(r -> {
            r.setAttendanceStatus(updated.getAttendanceStatus());
            r.setRemarks(updated.getRemarks());
            return attendanceRepository.save(enrich1(r));
        }).orElseThrow(() -> new RuntimeException("Record not found: " + id));
    }


    public void deleteRecord(Long id) { attendanceRepository.deleteById(id); }


    private void populateStudentName(AttendanceRecord record) {
        if (record == null || record.getStudentId() == null) return;
        if (record.getStudentName() != null && !record.getStudentName().isBlank()) return;
        studentRepository.findById(record.getStudentId())
                .map(Student::getFullName)
                .ifPresent(record::setStudentName);
    }

    private AttendanceRecord enrich1(AttendanceRecord r) { populateStudentName(r); return r; }

    private List<AttendanceRecord> enrich(List<AttendanceRecord> list) {
        list.forEach(this::populateStudentName);
        return list;
    }
}

