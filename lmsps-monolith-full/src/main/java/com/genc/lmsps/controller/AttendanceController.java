package com.genc.lmsps.controller;

import com.genc.lmsps.entity.AttendanceRecord;
import com.genc.lmsps.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AttendanceController — attendance records, percentage, at-risk analysis, reports.
 * Base URL: /api/attendance
 */
@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping("/records")
    public ResponseEntity<?> markAttendance(@RequestBody AttendanceRecord record) {
        return ResponseEntity.status(HttpStatus.CREATED).body(attendanceService.markAttendance(record));
    }

    @GetMapping("/records")
    public ResponseEntity<List<AttendanceRecord>> getAllRecords() {
        return ResponseEntity.ok(attendanceService.getAllRecords());
    }

    @GetMapping("/records/{id}")
    public ResponseEntity<?> getRecordById(@PathVariable Long id) {
        return attendanceService.getRecordById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/records/student/{studentId}")
    public ResponseEntity<List<AttendanceRecord>> getRecordsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(attendanceService.getRecordsByStudent(studentId));
    }

    @GetMapping("/records/course/{courseCode}")
    public ResponseEntity<List<AttendanceRecord>> getRecordsByCourse(@PathVariable String courseCode) {
        return ResponseEntity.ok(attendanceService.getRecordsByCourse(courseCode));
    }

    @GetMapping("/percentage")
    public ResponseEntity<?> getAttendancePercentage(
            @RequestParam Long studentId, @RequestParam String courseCode) {
        return ResponseEntity.ok(attendanceService.getAttendancePercentage(studentId, courseCode));
    }

    @GetMapping("/at-risk/{courseCode}")
    public ResponseEntity<List<Map<String, Object>>> flagAtRiskStudents(@PathVariable String courseCode) {
        return ResponseEntity.ok(attendanceService.flagAtRiskStudents(courseCode));
    }

    @GetMapping("/report/{studentId}")
    public ResponseEntity<?> generatePerformanceReport(@PathVariable Long studentId) {
        return ResponseEntity.ok(attendanceService.generatePerformanceReport(studentId));
    }

    @PutMapping("/records/{id}")
    public ResponseEntity<?> updateRecord(@PathVariable Long id, @RequestBody AttendanceRecord record) {
        try {
            return ResponseEntity.ok(attendanceService.updateRecord(id, record));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/records/{id}")
    public ResponseEntity<?> deleteRecord(@PathVariable Long id) {
        attendanceService.deleteRecord(id);
        return ResponseEntity.ok(Map.of("message", "Record deleted successfully"));
    }
}

